import { useEffect } from 'react';

export default function NotFound() {
  useEffect(() => {
    let robots = document.querySelector('meta[name="robots"]') as HTMLMetaElement | null;
    const previous = robots?.getAttribute('content') ?? null;

    if (!robots) {
      robots = document.createElement('meta');
      robots.setAttribute('name', 'robots');
      document.head.appendChild(robots);
    }

    robots.setAttribute('content', 'noindex, nofollow');
    return () => {
      if (previous === null) {
        robots?.remove();
      } else {
        robots?.setAttribute('content', previous);
      }
    };
  }, []);

  return (
    <main className="gf-page gf-not-found">
      <p className="gf-hero-badge">Ошибка 404</p>
      <h1>Страница не найдена</h1>
      <p>Такой страницы нет. Вернитесь на главную, чтобы узнать о GoatFood.</p>
      <a className="gf-button gf-button-primary" href="/">Вернуться на главную</a>
    </main>
  );
}
