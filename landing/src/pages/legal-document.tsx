import { useEffect } from 'react';
import { Link } from 'wouter';
import { ArrowLeft } from 'lucide-react';
import { type LegalDocument } from '@/content/legal';

type LegalDocumentPageProps = {
  document: LegalDocument;
};

export default function LegalDocumentPage({ document }: LegalDocumentPageProps) {
  useEffect(() => {
    const head = window.document;
    const descriptionMeta = head.querySelector('meta[name="description"]');
    const canonicalLink = head.querySelector('link[rel="canonical"]');
    const ogTitleMeta = head.querySelector('meta[property="og:title"]');
    const ogDescriptionMeta = head.querySelector('meta[property="og:description"]');
    const ogUrlMeta = head.querySelector('meta[property="og:url"]');
    const pageTitle = `${document.title} | RabEat`;
    const pageUrl = `https://rabeat.ru/${document.slug}`;

    const previous = {
      title: head.title,
      description: descriptionMeta?.getAttribute('content') ?? null,
      canonical: canonicalLink?.getAttribute('href') ?? null,
      ogTitle: ogTitleMeta?.getAttribute('content') ?? null,
      ogDescription: ogDescriptionMeta?.getAttribute('content') ?? null,
      ogUrl: ogUrlMeta?.getAttribute('content') ?? null,
    };

    head.title = pageTitle;
    descriptionMeta?.setAttribute('content', document.description);
    canonicalLink?.setAttribute('href', pageUrl);
    ogTitleMeta?.setAttribute('content', pageTitle);
    ogDescriptionMeta?.setAttribute('content', document.description);
    ogUrlMeta?.setAttribute('content', pageUrl);

    return () => {
      head.title = previous.title;
      descriptionMeta?.setAttribute('content', previous.description ?? '');
      canonicalLink?.setAttribute('href', previous.canonical ?? 'https://rabeat.ru/');
      ogTitleMeta?.setAttribute('content', previous.ogTitle ?? '');
      ogDescriptionMeta?.setAttribute('content', previous.ogDescription ?? '');
      ogUrlMeta?.setAttribute('content', previous.ogUrl ?? 'https://rabeat.ru/');
    };
  }, [document]);

  return (
    <main className="gf-page gf-legal-page">
      <div className="gf-container gf-legal">
        <header className="gf-legal-header">
          <Link href="/" className="gf-legal-back">
            <ArrowLeft size={17} aria-hidden="true" /> На главную
          </Link>
          <a href="/" aria-label="RabEat — на главную">
            <span className="gf-logo">
              <img src="/logo-icon.png" alt="" className="gf-logo-icon" width={295} height={367} />
              <span className="gf-logo-word">Rab<span className="gf-logo-eat">Eat</span></span>
            </span>
          </a>
        </header>
        <h1 className="gf-legal-title">{document.title}</h1>
        <div className="gf-legal-body">{document.body}</div>
      </div>
    </main>
  );
}
