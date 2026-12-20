import { ArrowRight, Check } from 'lucide-react';

const platformItems = [
  'Приложения для iOS и Android',
  'Сайт под вашим брендом',
  'Доставка и самовывоз',
  'Комиссия 3% с заказа',
];

type HomeHeroProps = {
  onContact: () => void;
};

export function HomeHero({ onContact }: HomeHeroProps) {
  return (
    <>
      <section className="gf-hero-shell">
        <div className="gf-hero-ambient" aria-hidden="true" />
        <div className="gf-container gf-hero" id="top" aria-labelledby="hero-title">
          <div className="gf-hero-copy">
            <h1 id="hero-title">
              <span className="gf-title-line"><span>Приложение и</span></span>
              <span className="gf-title-line"><span>сайт доставки</span></span>
              <span className="gf-title-line"><span>для вашего ресторана</span></span>
            </h1>
            <p className="gf-hero-lede">
              Запустим GoatFood под брендом вашего ресторана или кафе. Гости заказывают напрямую у вас,
              а администратор управляет заказами в удобной CRM.
            </p>
            <div className="gf-hero-actions">
              <button className="gf-button gf-button-primary" type="button" onClick={onContact}>
                Обсудить запуск <ArrowRight size={17} aria-hidden="true" />
              </button>
              <a className="gf-button gf-button-secondary" href="#product">
                Посмотреть возможности
              </a>
            </div>
            <ul className="gf-hero-assurances" aria-label="Условия запуска">
              <li><Check size={17} aria-hidden="true" /> Бесплатный запуск</li>
              <li><Check size={17} aria-hidden="true" /> Первый месяц — за наш счёт</li>
            </ul>
          </div>

          <div className="gf-hero-stage">
            <figure className="gf-hero-visual">
              <div className="gf-visual-top">
                <span>Ваш бренд</span>
                <span>Прямые заказы</span>
              </div>
              <div className="gf-hero-phones">
                <img
                  className="gf-guest-phone"
                  src="/guest-menu.png"
                  alt="Меню ресторана в брендированном мобильном приложении для гостей"
                  width="461"
                  height="1024"
                  loading="eager"
                  fetchPriority="high"
                  decoding="async"
                />
                <img
                  className="gf-admin-phone"
                  src="/admin-orders.png"
                  alt="Список заказов ресторана в приложении администратора GoatFood"
                  width="578"
                  height="1024"
                  loading="eager"
                  decoding="async"
                />
              </div>
              <figcaption>
                <span>Приложение гостя</span>
                <span>CRM администратора</span>
              </figcaption>
              <div className="gf-visual-note" aria-hidden="true">
                <strong>3%</strong>
                <span>только с заказа</span>
              </div>
            </figure>
          </div>
        </div>
      </section>

      <section className="gf-platform-strip" aria-label="Что входит в платформу">
        <div className="gf-marquee">
          <div className="gf-marquee-track">
            {[0, 1].map((copy) => (
              <div className="gf-marquee-group" key={copy} aria-hidden={copy === 1 ? true : undefined}>
                {platformItems.map((item) => <span key={item}>{item}</span>)}
              </div>
            ))}
          </div>
        </div>
      </section>
    </>
  );
}
