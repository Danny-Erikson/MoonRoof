const SWIPE_DISTANCE = 50; // CSS pixels from the starting point at release
const DRAG_SLOP = 5; // Ignore tiny movements when tapping
const SETTLE_MS = 230;

const PULL_EDGE = 40;      // pointer must start this close to the top edge
const PULL_DISTANCE = 60;  // downward travel that opens the account menu

const controls = [
  "a[href]",
  "button",
  "input",
  "textarea",
  "select",
  "label",
  "vaadin-button",
  "[contenteditable]",
  "[role=button]",
  "[role=slider]",
  "[data-no-swipe]",
].join(",");

class SwipeCarousel extends HTMLElement {
  #drag = null;
  #pull = null; // top-edge gesture, reported to the server as "moonroof-pull-down"
  #frame = null;
  #position = null; // In page widths. Can go below zero or beyond the last page.
  #targetPage = null;
  #savedStyles = null;
  #leadingSlide = null;
  #savedOrder = "";

  constructor() {
    super();

    this.addEventListener("pointerdown", (e) => {
      if (!this.#pull && e.clientY - this.getBoundingClientRect().top <= PULL_EDGE) {
        // A pull from the top edge belongs to the account menu, not to the carousel.
        this.#pull = { id: e.pointerId, y: e.clientY, fired: false };
        return;
      }

      if (
        this.#drag ||
        !e.isPrimary ||
        e.button !== 0 ||
        this.childElementCount < 2
      )
        return;
      if (e.composedPath().some((el) => el.matches?.(controls))) return;

      this.setPointerCapture(e.pointerId);
      this.#drag = { id: e.pointerId, x: e.clientX, y: e.clientY };
    });

    this.addEventListener("pointermove", (e) => {
      const pull = this.#pull;
      if (pull?.id === e.pointerId) {
        if (!pull.fired && e.clientY - pull.y >= PULL_DISTANCE) {
          pull.fired = true;
          this.dispatchEvent(new CustomEvent("moonroof-pull-down", { bubbles: true }));
        }
        return;
      }

      const drag = this.#drag;
      if (drag?.id !== e.pointerId) return;

      const dx = e.clientX - drag.x;
      const dy = e.clientY - drag.y;

      if (drag.page === undefined) {
        if (Math.max(Math.abs(dx), Math.abs(dy)) < DRAG_SLOP) return;
        // Leave vertical gestures to the screen's own scroll container.
        if (Math.abs(dx) <= Math.abs(dy) || !this.clientWidth) {
          this.#drag = null;
          return;
        }
        this.#takeOverScroll();
        drag.from = this.#position;
        drag.page = Math.round(drag.from);
      }

      // A single swipe can reveal one neighbor on either side.
      if (!this.clientWidth) return;
      const next = drag.from - dx / this.clientWidth;
      this.#show(Math.max(drag.page - 1, Math.min(drag.page + 1, next)));
    });

    this.addEventListener("pointerup", (e) => this.#finish(e, false));
    this.addEventListener("pointercancel", (e) => this.#finish(e, true));
    this.addEventListener("lostpointercapture", (e) => this.#finish(e, true));

    this.addEventListener("keydown", (e) => {
      if (
        this.#drag ||
        !this.clientWidth ||
        e.target !== this ||
        this.childElementCount < 2
      )
        return;
      if (e.altKey || e.ctrlKey || e.metaKey) return;
      if (e.key !== "ArrowLeft" && e.key !== "ArrowRight") return;

      e.preventDefault();
      const page =
        this.#targetPage ?? Math.round(this.scrollLeft / this.clientWidth);
      this.#settle(page + (e.key === "ArrowRight" ? 1 : -1));
    });
  }

  #finish(e, cancelled) {
    if (this.#pull?.id === e.pointerId) this.#pull = null;

    const drag = this.#drag;
    if (drag?.id !== e.pointerId) return;
    this.#drag = null;

    const dx = e.clientX - drag.x;
    const dy = e.clientY - drag.y;
    const commit =
      !cancelled &&
      Math.abs(dx) >= SWIPE_DISTANCE &&
      Math.abs(dx) > Math.abs(dy);

    // A tap should not interrupt an animation already in progress.
    if (drag.page === undefined && (!commit || !this.clientWidth)) return;
    const page =
      drag.page ??
      Math.round(this.#position ?? this.scrollLeft / this.clientWidth);
    this.#settle(commit ? page - Math.sign(dx) : page);
  }

  #takeOverScroll() {
    // A new drag can pick up an unfinished animation, even across the seam.
    if (this.#frame !== null) cancelAnimationFrame(this.#frame);
    this.#frame = null;
    this.#targetPage = null;
    if (this.#savedStyles) return;
    this.#position = this.clientWidth ? this.scrollLeft / this.clientWidth : 0;
    this.#savedStyles = {
      scrollSnapType: this.style.scrollSnapType,
      scrollBehavior: this.style.scrollBehavior,
      overflowAnchor: this.style.overflowAnchor,
    };
    this.style.scrollSnapType = "none";
    this.style.scrollBehavior = "auto";
    this.style.overflowAnchor = "none";
  }

  #show(position) {
    this.#position = position;
    const count = this.childElementCount;
    let page = count > 1 ? position % count : 0;
    if (page < 0) page += count;

    // At the seam, temporarily lay out [last, first, ...] using flex order.
    // Update the offset in the same frame. Vaadin's DOM order never changes.
    const crossing = count > 1 && page > count - 1;
    this.#putFirst(crossing ? this.lastElementChild : null);
    const offset = crossing ? page - (count - 1) : page;
    this.scrollLeft = offset * this.clientWidth;
  }

  #putFirst(slide) {
    if (slide === this.#leadingSlide) return;
    if (this.#leadingSlide) this.#leadingSlide.style.order = this.#savedOrder;
    this.#leadingSlide = slide;
    if (slide) {
      this.#savedOrder = slide.style.order;
      slide.style.order = "-1";
    }
  }

  #settle(page) {
    this.#takeOverScroll();
    this.#targetPage = page;
    const from = this.#position;
    if (
      from === page ||
      !this.clientWidth ||
      this.childElementCount < 2 ||
      matchMedia("(prefers-reduced-motion: reduce)").matches
    ) {
      this.#show(page);
      this.#restoreSnap();
      return;
    }

    const start = performance.now();
    const tick = (now) => {
      const t = Math.min(1, Math.max(0, (now - start) / SETTLE_MS));
      const eased = 1 - (1 - t) ** 3;
      this.#show(t === 1 ? page : from + (page - from) * eased);
      if (t < 1) this.#frame = requestAnimationFrame(tick);
      else this.#restoreSnap();
    };
    this.#frame = requestAnimationFrame(tick);
  }

  #restoreSnap() {
    this.#putFirst(null);
    if (this.#savedStyles) Object.assign(this.style, this.#savedStyles);
    this.#savedStyles = null;
    this.#position = null;
    this.#frame = null;
    this.#targetPage = null;
  }

  disconnectedCallback() {
    this.#drag = null;
    this.#pull = null;
    if (this.#frame !== null) cancelAnimationFrame(this.#frame);
    this.#restoreSnap();
  }
}

if (!customElements.get("swipe-carousel")) {
  customElements.define("swipe-carousel", SwipeCarousel);
}
