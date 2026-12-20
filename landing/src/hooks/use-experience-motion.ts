import { useEffect, type RefObject } from 'react';

const revealSelector = [
  '.gf-section-head',
  '.gf-product-item',
  '.gf-product-note',
  '.gf-steps',
  '.gf-launch-note',
  '.gf-pricing-grid',
  '.gf-geo-compact',
  '.gf-faq-grid',
  '.gf-final-grid',
].join(',');

const easeOut = 'cubic-bezier(0.23, 1, 0.32, 1)';

export function useExperienceMotion(ref: RefObject<HTMLElement | null>) {
  useEffect(() => {
    const root = ref.current;
    if (!root) return;

    const motionPreference = window.matchMedia('(prefers-reduced-motion: reduce)');
    const finePointer = window.matchMedia('(hover: hover) and (pointer: fine)');
    const visual = root.querySelector<HTMLElement>('.gf-hero-visual');
    const animations = new Set<Animation>();
    let revealObserver: IntersectionObserver | undefined;
    let frame = 0;

    const resetTilt = () => {
      if (!visual) return;
      visual.style.setProperty('--gf-tilt-x', '0deg');
      visual.style.setProperty('--gf-tilt-y', '0deg');
    };

    if (!motionPreference.matches && 'IntersectionObserver' in window) {
      revealObserver = new IntersectionObserver((entries, observer) => {
        for (const entry of entries) {
          if (!entry.isIntersecting) continue;
          const element = entry.target as HTMLElement;
          observer.unobserve(element);
          if (typeof element.animate !== 'function') continue;

          const animation = element.animate([
            { opacity: 0, transform: 'translateY(24px) scale(0.99)' },
            { opacity: 1, transform: 'translateY(0) scale(1)' },
          ], {
            duration: 540,
            easing: easeOut,
            fill: 'both',
          });

          animations.add(animation);
          animation.onfinish = () => {
            animations.delete(animation);
            animation.cancel();
          };
        }
      }, { rootMargin: '0px 0px -8% 0px', threshold: 0.08 });

      root.querySelectorAll<HTMLElement>(revealSelector).forEach((element) => revealObserver?.observe(element));
    }

    const onPointerMove = (event: PointerEvent) => {
      if (!visual || motionPreference.matches || !finePointer.matches) return;
      const bounds = visual.getBoundingClientRect();
      const x = (event.clientX - bounds.left) / bounds.width - 0.5;
      const y = (event.clientY - bounds.top) / bounds.height - 0.5;
      cancelAnimationFrame(frame);
      frame = requestAnimationFrame(() => {
        visual.style.setProperty('--gf-tilt-x', `${(-y * 6).toFixed(2)}deg`);
        visual.style.setProperty('--gf-tilt-y', `${(x * 8).toFixed(2)}deg`);
      });
    };

    const onPointerLeave = () => {
      cancelAnimationFrame(frame);
      resetTilt();
    };

    const onMotionPreferenceChange = () => {
      if (!motionPreference.matches) return;
      revealObserver?.disconnect();
      animations.forEach((animation) => animation.cancel());
      animations.clear();
      resetTilt();
    };

    if (visual && !motionPreference.matches) {
      visual.addEventListener('pointermove', onPointerMove);
      visual.addEventListener('pointerleave', onPointerLeave);
    }
    motionPreference.addEventListener('change', onMotionPreferenceChange);

    return () => {
      cancelAnimationFrame(frame);
      revealObserver?.disconnect();
      animations.forEach((animation) => animation.cancel());
      visual?.removeEventListener('pointermove', onPointerMove);
      visual?.removeEventListener('pointerleave', onPointerLeave);
      motionPreference.removeEventListener('change', onMotionPreferenceChange);
    };
  }, [ref]);
}
