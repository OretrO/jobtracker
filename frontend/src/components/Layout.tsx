import { Link, NavLink, Outlet, useLocation } from 'react-router';
import { ErrorBoundary } from './ErrorBoundary';
import { useFollowUpCount } from './FollowUpCount';

export function Layout() {
  const { count } = useFollowUpCount();
  const { pathname } = useLocation();

  return (
    <>
      <a className="skip-link" href="#main">
        Aller au contenu
      </a>
      <header className="app-header">
        <div className="container header-inner">
          <Link to="/applications" className="brand">
            JobTracker
          </Link>
          <nav aria-label="Navigation principale">
            <ul className="nav-list">
              <li>
                <NavLink to="/applications">Candidatures</NavLink>
              </li>
              <li>
                <NavLink to="/companies">Entreprises</NavLink>
              </li>
              <li>
                <NavLink to="/follow-ups">
                  À relancer
                  {count !== null && (
                    <span className={count > 0 ? 'nav-count nav-count-active' : 'nav-count'}>
                      <span className="visually-hidden"> (</span>
                      {count}
                      <span className="visually-hidden">)</span>
                    </span>
                  )}
                </NavLink>
              </li>
              <li>
                <NavLink to="/stats">Statistiques</NavLink>
              </li>
            </ul>
          </nav>
        </div>
      </header>
      <main id="main" className="container main">
        <ErrorBoundary resetKey={pathname}>
          <Outlet />
        </ErrorBoundary>
      </main>
    </>
  );
}
