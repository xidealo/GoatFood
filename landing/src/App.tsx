import { type FormEvent, type ReactNode, useEffect, useRef, useState } from 'react';
import {
  ArrowRight,
  Check,
  ChevronDown,
  MapPin,
  Menu,
  X,
} from 'lucide-react';
import { Link, Route, Switch, Router as WouterRouter, useLocation } from 'wouter';

import { ErrorBoundary } from '@/components/error-boundary';
import { HomeHero } from '@/components/home-hero';
import { useExperienceMotion } from '@/hooks/use-experience-motion';
import NotFound from '@/pages/not-found';
import LegalDocumentPage from '@/pages/legal-document';
import { getLegalDocument } from '@/content/legal';

const faqs = [
  {
    question: 'Что получает ресторан?',
    answer:
      'Мобильное приложение для iOS и Android, сайт для заказов и приложение администратора. Всё оформляется под бренд вашего ресторана или кафе и работает как единая система.',
  },
  {
    question: 'Это разработка приложения с нуля?',
    answer:
      'Нет. RabEat — готовая платформа, которую мы настраиваем под ваш бренд. Поэтому не нужно оплачивать долгую разработку с нуля: мы брендируем продукт, добавляем меню и настраиваем сценарии заказа.',
  },
  {
    question: 'Сколько стоит запуск и использование?',
    answer:
      'Запуск — без отдельной платы, абонентской платы нет. Основная модель — комиссия 3% с заказа. Первый месяц — за наш счёт. Состав запуска и возможные дополнительные работы согласуем до старта.',
  },
  {
    question: 'Сколько занимает запуск?',
    answer:
      'Первую версию меню собираем в течение нескольких рабочих дней после получения материалов. Сроки публикации мобильных приложений дополнительно зависят от модерации App Store и Google Play.',
  },
  {
    question: 'Можно подключить только самовывоз?',
    answer:
      'Да. Можно включить только самовывоз, только доставку или оба варианта. Режим можно менять под загрузку кухни и наличие курьеров, а ожидаемое время доставки гость увидит при оформлении заказа.',
  },
  {
    question: 'Чем RabEat отличается от агрегатора?',
    answer:
      'RabEat — ваш собственный канал продаж, а не маркетплейс. Гость заказывает напрямую у вас через приложение или сайт под вашим брендом, а заказ попадает администратору ресторана.',
  },
];

const geoRegions = [
  {
    title: 'Тверская область',
    cities:
      'Тверь, Ржев, Торжок, Вышний Волочёк, Кимры, Конаково, Бологое, Удомля, Осташков, Бежецк, Кашин и Лихославль.',
  },
  {
    title: 'Москва и Московская область',
    cities:
      'Москва, Химки, Мытищи, Балашиха, Подольск, Красногорск, Одинцово, Люберцы, Королёв, Домодедово, Щёлково, Сергиев Посад, Клин и Дмитров.',
  },
  {
    title: 'Ярославская область',
    cities:
      'Ярославль, Рыбинск, Переславль-Залесский, Тутаев, Углич, Ростов, Гаврилов-Ям и Данилов.',
  },
];

function Logo() {
  return (
    <span className="gf-logo" aria-label="RabEat">
      <img src="/logo-icon.png" alt="" className="gf-logo-icon" width={295} height={367} />
      <span className="gf-logo-word">Rab<span className="gf-logo-eat">Eat</span></span>
    </span>
  );
}

type ContactModalProps = {
  onClose: () => void;
};

const LEAD_URL = 'https://api.web3forms.com/submit';
const LEAD_ERROR = 'Не удалось отправить заявку. Попробуйте ещё раз или напишите на shavl.mark@yandex.ru.';

function ContactModal({ onClose }: ContactModalProps) {
  const [sent, setSent] = useState(false);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const dialogRef = useRef<HTMLDivElement>(null);
  const nameRef = useRef<HTMLInputElement>(null);

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const form = event.currentTarget;
    const accessKey = import.meta.env.VITE_WEB3FORMS_KEY;

    if (!accessKey) {
      setError(LEAD_ERROR);
      return;
    }

    const data = {
      access_key: accessKey,
      subject: 'Заявка RabEat',
      name: (form.elements.namedItem('name') as HTMLInputElement).value,
      contact: (form.elements.namedItem('contact') as HTMLInputElement).value,
      email: (form.elements.namedItem('email') as HTMLInputElement).value,
      restaurant: (form.elements.namedItem('restaurant') as HTMLInputElement).value,
    };

    setSending(true);
    setError(null);

    try {
      const response = await fetch(LEAD_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      });
      const result = (await response.json().catch(() => null)) as { success?: boolean } | null;

      if (!response.ok || !result?.success) {
        setError(LEAD_ERROR);
        return;
      }

      setSent(true);
    } catch {
      setError(LEAD_ERROR);
    } finally {
      setSending(false);
    }
  };

  useEffect(() => {
    const previousFocus = document.activeElement as HTMLElement | null;
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    nameRef.current?.focus();

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        onClose();
        return;
      }

      if (event.key !== 'Tab' || !dialogRef.current) return;

      const focusable = Array.from(
        dialogRef.current.querySelectorAll<HTMLElement>(
          'a[href], button:not([disabled]), input:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])',
        ),
      ).filter((element) => element.offsetParent !== null);

      if (focusable.length === 0) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];

      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault();
        last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault();
        first.focus();
      }
    };

    document.addEventListener('keydown', onKeyDown);
    return () => {
      document.body.style.overflow = previousOverflow;
      document.removeEventListener('keydown', onKeyDown);
      previousFocus?.focus();
    };
  }, [onClose]);

  return (
    <div
      className="gf-modal-backdrop"
      role="presentation"
      onMouseDown={(event) => event.target === event.currentTarget && onClose()}
    >
      <div
        ref={dialogRef}
        className="gf-modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="contact-title"
        aria-describedby="contact-intro"
      >
        <button className="gf-modal-close" type="button" onClick={onClose} aria-label="Закрыть форму">
          <X size={20} aria-hidden="true" />
        </button>

        {sent ? (
          <div className="gf-success" role="status">
            <h2 id="contact-title">Заявка отправлена</h2>
            <p id="contact-intro">
              Спасибо! Мы свяжемся с вами в течение рабочего дня, чтобы обсудить ваш ресторан и показать RabEat.
            </p>
            <button className="gf-button gf-button-primary" type="button" onClick={onClose}>
              Закрыть
            </button>
          </div>
        ) : (
          <>
            <p className="gf-modal-kicker">Знакомство на 20 минут</p>
            <h2 id="contact-title">Обсудим ваш ресторан</h2>
            <p id="contact-intro" className="gf-modal-intro">
              Расскажите о заведении — покажем, как могут выглядеть ваши приложение и сайт.
            </p>

            <form className="gf-form" onSubmit={submit}>
              <label htmlFor="contact-name">
                Ваше имя
                <input
                  ref={nameRef}
                  id="contact-name"
                  name="name"
                  autoComplete="name"
                  placeholder="Как к вам обращаться?"
                  required
                />
              </label>
              <label htmlFor="contact-restaurant">
                Ресторан и город
                <input
                  id="contact-restaurant"
                  name="restaurant"
                  autoComplete="organization"
                  placeholder="Например, Густопаб, Тверь"
                  required
                />
              </label>
              <label htmlFor="contact-contact">
                Телефон или Telegram
                <input
                  id="contact-contact"
                  name="contact"
                  placeholder="Как с вами связаться?"
                  required
                />
              </label>
              <label htmlFor="contact-email">
                Почта <span>необязательно</span>
                <input
                  id="contact-email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  placeholder="hello@mail.ru"
                />
              </label>

              {error ? <p className="gf-form-error" role="alert">{error}</p> : null}

              <button className="gf-button gf-button-primary" type="submit" disabled={sending}>
                {sending ? 'Отправляем…' : 'Отправить заявку'}
                {!sending && <ArrowRight size={17} aria-hidden="true" />}
              </button>
              <p className="gf-form-consent">
                Нажимая кнопку, вы соглашаетесь с <Link href="/privacy-policy">политикой конфиденциальности</Link>.
              </p>
            </form>
          </>
        )}
      </div>
    </div>
  );
}

type HeaderProps = {
  onContact: () => void;
};

function Header({ onContact }: HeaderProps) {
  const [menuOpen, setMenuOpen] = useState(false);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') setMenuOpen(false);
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, []);

  const closeMenu = () => setMenuOpen(false);
  const openContact = () => {
    setMenuOpen(false);
    onContact();
  };

  return (
    <header className="gf-header">
      <div className="gf-container gf-header-inner">
        <a href="#top" className="gf-logo-link" onClick={closeMenu} aria-label="RabEat — на главную">
          <Logo />
        </a>

        <nav id="main-navigation" className={`gf-nav ${menuOpen ? 'is-open' : ''}`} aria-label="Основная навигация">
          <a href="#features" onClick={closeMenu}>Возможности</a>
          <a href="#how-it-works" onClick={closeMenu}>Как запуститься</a>
          <a href="#pricing" onClick={closeMenu}>Стоимость</a>
          <a href="#faq" onClick={closeMenu}>Вопросы</a>
          <button className="gf-button gf-button-primary gf-mobile-contact" type="button" onClick={openContact}>
            Обсудить запуск
          </button>
        </nav>

        <div className="gf-header-actions">
          <button className="gf-header-contact" type="button" onClick={openContact}>
            Обсудить запуск <ArrowRight size={16} aria-hidden="true" />
          </button>
          <button
            className="gf-menu-toggle"
            type="button"
            onClick={() => setMenuOpen((open) => !open)}
            aria-label={menuOpen ? 'Закрыть меню' : 'Открыть меню'}
            aria-expanded={menuOpen}
            aria-controls="main-navigation"
          >
            {menuOpen ? <X size={22} aria-hidden="true" /> : <Menu size={22} aria-hidden="true" />}
          </button>
        </div>
      </div>
    </header>
  );
}

type HomeProps = {
  onContact: () => void;
};

function Home({ onContact }: HomeProps) {
  const pageRef = useRef<HTMLElement>(null);
  useExperienceMotion(pageRef);

  return (
    <main className="gf-page" ref={pageRef}>
      <Header onContact={onContact} />
      <div className="gf-scroll-progress" aria-hidden="true" />

      <HomeHero onContact={onContact} />

      <section className="gf-dark gf-section gf-product-section" id="product" aria-labelledby="product-title">
        <span className="gf-anchor-alias" id="features" aria-hidden="true" />
        <div className="gf-container">
          <div className="gf-section-head">
            <h2 id="product-title">Всё для прямых заказов — в одной системе</h2>
            <p>
              Приложение и сайт под вашим брендом для гостей, CRM для вашей команды.
              От выбора блюд до выдачи заказа все работают в едином процессе.
            </p>
          </div>

          <div className="gf-product-grid">
            <article className="gf-product-item">
              <div className="gf-product-media gf-phone-media">
                <img
                  src="/guest-menu.png"
                  alt="Категории, блюда и корзина в мобильном приложении ресторана"
                  width="461"
                  height="1024"
                  loading="lazy"
                  decoding="async"
                />
              </div>
              <div className="gf-product-copy">
                <p className="gf-product-role">iOS и Android</p>
                <h3>Приложение под вашим брендом</h3>
                <ul className="gf-check-list">
                  <li><Check size={17} aria-hidden="true" /> Ваши название, логотип и фирменные цвета</li>
                  <li><Check size={17} aria-hidden="true" /> Понятное меню с фотографиями и ценами</li>
                  <li><Check size={17} aria-hidden="true" /> Доставка или самовывоз на выбор</li>
                  <li><Check size={17} aria-hidden="true" /> Актуальный статус без звонка администратору</li>
                </ul>
              </div>
            </article>

            <article className="gf-product-item">
              <a
                className="gf-product-media gf-web-media"
                href="https://gustopub.ru/"
                target="_blank"
                rel="noreferrer"
                aria-label="Открыть сайт Густопаба в новой вкладке"
              >
                <span className="gf-browser-bar" aria-hidden="true">
                  <span className="gf-browser-dots"><i /><i /><i /></span>
                  <span className="gf-browser-address">gustopub.ru</span>
                </span>
                <img
                  src="/gustopub-web.webp"
                  alt="Меню с фотографиями, ценами и корзиной на сайте Густопаба"
                  width="1200"
                  height="833"
                  loading="lazy"
                  decoding="async"
                />
              </a>
              <div className="gf-product-copy">
                <p className="gf-product-role">Сайт для заказов</p>
                <h3>Заказ без установки приложения</h3>
                <ul className="gf-check-list">
                  <li><Check size={17} aria-hidden="true" /> Открывается по ссылке на телефоне и компьютере</li>
                  <li><Check size={17} aria-hidden="true" /> То же меню и понятный путь к заказу</li>
                  <li><Check size={17} aria-hidden="true" /> Ещё один прямой канал продаж под вашим брендом</li>
                </ul>
                <div className="gf-product-proof">
                  <span>Работающий пример</span>
                  <strong>Густопаб, Кимры</strong>
                  <nav className="gf-case-links" aria-label="Сайт и приложения Густопаба">
                    <a href="https://gustopub.ru/" target="_blank" rel="noreferrer">
                      Сайт <ArrowRight size={16} aria-hidden="true" />
                    </a>
                    <a href="https://apps.apple.com/ru/app/id6450189862" target="_blank" rel="noreferrer">
                      App Store <ArrowRight size={16} aria-hidden="true" />
                    </a>
                    <a href="https://play.google.com/store/apps/details?id=com.bunbeauty.gustopub" target="_blank" rel="noreferrer">
                      Google Play <ArrowRight size={16} aria-hidden="true" />
                    </a>
                  </nav>
                </div>
              </div>
            </article>

            <article className="gf-product-item">
              <div className="gf-product-media gf-phone-media">
                <img
                  src="/admin-order.png"
                  alt="Карточка заказа с составом, адресом и статусом в CRM ресторана"
                  width="461"
                  height="1024"
                  loading="lazy"
                  decoding="async"
                />
              </div>
              <div className="gf-product-copy">
                <p className="gf-product-role">CRM для вашей команды</p>
                <h3>Заказы под контролем</h3>
                <ul className="gf-check-list">
                  <li><Check size={17} aria-hidden="true" /> Заказы и статусы в отдельном приложении для команды</li>
                  <li><Check size={17} aria-hidden="true" /> Стоп-лист скрывает недоступные позиции</li>
                  <li><Check size={17} aria-hidden="true" /> Настройка режима и времени доставки</li>
                </ul>
              </div>
            </article>
          </div>

          <div className="gf-product-note">
            <strong>Свой канал продаж, а не чужая витрина</strong>
            <p>
              В отличие от агрегатора, гость заказывает напрямую у вас.
              А готовая платформа избавляет от долгой разработки с нуля.
            </p>
          </div>
        </div>
      </section>

      <section className="gf-container gf-section" id="how-it-works" aria-labelledby="launch-title">
        <div className="gf-section-head">
          <h2 id="launch-title">Запускаем без долгой разработки с нуля</h2>
          <p>
            RabEat — готовая платформа. Мы настраиваем её под ваш бренд и процессы,
            а вы получаете понятный план запуска.
          </p>
        </div>

        <ol className="gf-steps">
          <li>
            <span className="gf-step-number" aria-hidden="true">1</span>
            <div>
              <h3>Обсуждаем задачу</h3>
              <p>За 20 минут разбираемся в формате заведения, доставке и ваших планах.</p>
            </div>
          </li>
          <li>
            <span className="gf-step-number" aria-hidden="true">2</span>
            <div>
              <h3>Собираем вашу версию</h3>
              <p>Добавляем логотип, фирменные цвета и меню. Первую версию готовим несколько рабочих дней.</p>
            </div>
          </li>
          <li>
            <span className="gf-step-number" aria-hidden="true">3</span>
            <div>
              <h3>Запускаем и помогаем</h3>
              <p>Проверяем сценарии заказа, публикуем сайт и приложения, остаёмся на связи после запуска.</p>
            </div>
          </li>
        </ol>

        <div className="gf-launch-note">
          <div>
            <strong>Что подготовить для старта</strong>
            <ul className="gf-launch-checklist">
              <li><Check size={17} aria-hidden="true" /> Логотип и фирменные цвета</li>
              <li><Check size={17} aria-hidden="true" /> Меню с ценами и фотографиями</li>
              <li><Check size={17} aria-hidden="true" /> Условия доставки и самовывоза</li>
            </ul>
            <p>Если каких-то материалов пока нет, подскажем, с чего начать.</p>
          </div>
          <button className="gf-text-link" type="button" onClick={onContact}>
            Обсудить мой запуск <ArrowRight size={17} aria-hidden="true" />
          </button>
        </div>
      </section>

      <section className="gf-pricing gf-section" id="pricing" aria-labelledby="pricing-title">
        <div className="gf-container gf-pricing-grid">
          <div className="gf-rate">
            <strong>3%</strong>
            <p>комиссия с заказа</p>
          </div>
          <div>
            <h2 id="pricing-title">Платите только за реальные заказы</h2>
            <p className="gf-pricing-lede">
              Без платы за разработку и абонентских платежей. Условия понятны до запуска.
            </p>
            <ul className="gf-pricing-list">
              <li><Check size={18} aria-hidden="true" /> 0 ₽ за запуск</li>
              <li><Check size={18} aria-hidden="true" /> 0 ₽ абонентская плата</li>
              <li><Check size={18} aria-hidden="true" /> Первый месяц — за наш счёт</li>
              <li><Check size={18} aria-hidden="true" /> Без обязательств на год</li>
            </ul>
            <p className="gf-price-example">
              Например, после льготного периода комиссия с заказа на 1 000 ₽ составит 30 ₽.
            </p>
            <p className="gf-pricing-terms">
              На встрече отдельно разберём эквайринг, аккаунты магазинов приложений и дополнительные работы,
              чтобы возможные расходы были понятны до запуска.
            </p>
            <button className="gf-button gf-button-primary" type="button" onClick={onContact}>
              Обсудить стоимость <ArrowRight size={17} aria-hidden="true" />
            </button>
          </div>
        </div>
      </section>

      <section className="gf-container gf-geo-compact" id="geo" aria-labelledby="geo-title">
        <div className="gf-geo-location">
          <MapPin size={24} strokeWidth={1.7} aria-hidden="true" />
          <div>
            <h2 id="geo-title">Тверь, Москва, Ярославль и области</h2>
            <p>Запускаем в областных центрах и небольших городах. Другой город? Обсудим возможность запуска.</p>
          </div>
        </div>
        <button className="gf-text-link" type="button" onClick={onContact}>
          Проверить мой город <ArrowRight size={17} aria-hidden="true" />
        </button>
        <details className="gf-geo-details">
          <summary>
            <span>Показать города</span>
            <ChevronDown size={19} aria-hidden="true" />
          </summary>
          <div className="gf-geo-city-list">
            {geoRegions.map((region) => (
              <article key={region.title}>
                <h3>{region.title}</h3>
                <p>{region.cities}</p>
              </article>
            ))}
          </div>
        </details>
      </section>

      <section className="gf-faq gf-section" id="faq" aria-labelledby="faq-title">
        <div className="gf-container gf-faq-grid">
          <div className="gf-faq-intro">
            <h2 id="faq-title">Вопросы перед запуском</h2>
            <p>Коротко о платформе, сроках и стоимости.</p>
            <button className="gf-text-link" type="button" onClick={onContact}>
              Задать свой вопрос <ArrowRight size={17} aria-hidden="true" />
            </button>
          </div>
          <div className="gf-faq-list">
            {faqs.map((faq) => (
              <details className="gf-faq-item" key={faq.question}>
                <summary>
                  <span>{faq.question}</span>
                  <ChevronDown size={20} aria-hidden="true" />
                </summary>
                <div className="gf-faq-answer"><p>{faq.answer}</p></div>
              </details>
            ))}
          </div>
        </div>
      </section>

      <section className="gf-final gf-section" aria-labelledby="final-title">
        <div className="gf-container gf-final-grid">
          <h2 id="final-title">Покажем RabEat на примере вашего ресторана</h2>
          <div>
            <p>20 минут, чтобы разобраться в возможностях и понять, как запустить свой канал прямых заказов.</p>
            <button className="gf-button gf-button-primary" type="button" onClick={onContact}>
              Получить демонстрацию <ArrowRight size={17} aria-hidden="true" />
            </button>
          </div>
        </div>
      </section>

      <footer className="gf-footer">
        <div className="gf-container">
          <div className="gf-footer-main">
            <a href="#top" aria-label="RabEat — наверх"><Logo /></a>
            <a href="mailto:shavl.mark@yandex.ru">shavl.mark@yandex.ru</a>
          </div>
          <div className="gf-footer-links">
            <nav aria-label="Наши приложения">
              <a href="https://apps.apple.com/ru/developer/mark-shavlovskiy/id1651086345" target="_blank" rel="noreferrer">App Store</a>
              <a href="https://play.google.com/store/apps/developer?id=xIdealo&amp;hl=ru" target="_blank" rel="noreferrer">Google Play</a>
              <a href="https://play.google.com/store/apps/details?id=com.bunbeauty.fooddeliveryadmin&amp;hl=ru" target="_blank" rel="noreferrer">Приложение администратора</a>
            </nav>
            <nav aria-label="Юридические документы">
              <Link href="/user-agreement">Пользовательское соглашение</Link>
              <Link href="/privacy-policy">Политика конфиденциальности</Link>
              <Link href="/terms-of-service">Условия предоставления услуг</Link>
            </nav>
          </div>
          <p className="gf-footer-legal">
            © 2026 ИП Шавловский Марк Вячеславович · ОГРНИП 322695200049377 · ИНН 691010434605
          </p>
        </div>
      </footer>
    </main>
  );
}

function HomeWithModal() {
  const [modalOpen, setModalOpen] = useState(false);
  return (
    <>
      <Home onContact={() => setModalOpen(true)} />
      {modalOpen && <ContactModal onClose={() => setModalOpen(false)} />}
    </>
  );
}

function RoutedErrorBoundary({ children }: { children: ReactNode }) {
  const [location] = useLocation();
  return <ErrorBoundary resetKey={location}>{children}</ErrorBoundary>;
}

function LegalRoute({ slug }: { slug: string }) {
  const document = getLegalDocument(slug);
  if (!document) return <NotFound />;
  return <LegalDocumentPage document={document} />;
}

function Router() {
  return (
    <RoutedErrorBoundary>
      <Switch>
        <Route path="/" component={HomeWithModal} />
        <Route path="/user-agreement">{() => <LegalRoute slug="user-agreement" />}</Route>
        <Route path="/privacy-policy">{() => <LegalRoute slug="privacy-policy" />}</Route>
        <Route path="/terms-of-service">{() => <LegalRoute slug="terms-of-service" />}</Route>
        <Route component={NotFound} />
      </Switch>
    </RoutedErrorBoundary>
  );
}

function App() {
  return (
    <WouterRouter base={import.meta.env.BASE_URL.replace(/\/$/, '')}>
      <Router />
    </WouterRouter>
  );
}

export default App;
