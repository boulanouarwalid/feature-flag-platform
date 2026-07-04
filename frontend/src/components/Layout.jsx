import { NavLink, Outlet } from 'react-router-dom';
import { useI18n } from '../i18n';

export default function Layout() {
  const { t, lang, setLang } = useI18n();

  return (
    <div className="layout">
      <nav className="navbar">
        <div className="nav-brand">FFP</div>
        <div className="nav-links">
          <NavLink to="/" end>{t('nav.features')}</NavLink>
          <NavLink to="/domains">{t('nav.domains')}</NavLink>
          <NavLink to="/dashboard">{t('nav.dashboard')}</NavLink>
          <NavLink to="/evaluate">{t('nav.evaluate')}</NavLink>
        </div>
        <select
          className="lang-switch"
          value={lang}
          onChange={(e) => setLang(e.target.value)}
        >
          <option value="en">EN</option>
          <option value="fr">FR</option>
        </select>
      </nav>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
