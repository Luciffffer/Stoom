import { Users, Menu, X } from 'lucide-react';
import { Button } from '@/components/ui/button.tsx';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { ButtonGroup } from '@/components/ui/button-group.tsx';
import { LayoutContext } from '@/context/layout/layout-context.tsx';
import UserMenu from '@/components/layout/user-menu.tsx';
import NavigationLinks from '@/components/layout/header/navigation-links.tsx';
import HeaderLogo from '@/components/layout/header/header-logo.tsx';
import MobileMenu from '@/components/layout/header/mobile-menu.tsx';
import { NotificationBell } from '@/components/layout/header/notification-bell.tsx';

import { useNotificationSocket } from '@/hooks/notifications/use-notification-socket';

export default function Header() {
  useNotificationSocket();
  const { isAuthenticated, login, isInitialised } = useContext(SecurityContext);
  const { toggleSocialSidebar, isSocialSidebarOpen } =
    useContext(LayoutContext);
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  const navigationItems = [
    { title: 'Home', href: '/', showWhen: 'always' },
    { title: 'Store', href: '/games', showWhen: 'always' },
    { title: 'Library', href: '/library', showWhen: 'authenticated' },
    { title: 'Cosmetics', href: '/cosmetics', showWhen: 'authenticated' },
  ];

  const visibleNavItems = navigationItems.filter(
    item =>
      item.showWhen === 'always' ||
      (item.showWhen === 'authenticated' && isAuthenticated())
  );

  return (
    <>
      <div className="sticky top-0 px-6 z-50 backdrop-blur-md bg-background/50">
        <header className="flex gap-4 h-16 mx-auto w-full max-w-7xl items-center">
          <div className="flex gap-4 items-center">
            <HeaderLogo />

            <NavigationLinks items={visibleNavItems} />

            <Button
              variant="ghost"
              size="icon"
              className="md:hidden"
              onClick={() => setIsMenuOpen(!isMenuOpen)}
            >
              {isMenuOpen ? (
                <X className="h-5 w-5" />
              ) : (
                <Menu className="h-5 w-5" />
              )}
            </Button>
          </div>

          <div className="flex gap-3 md:gap-6 ml-auto items-center">
            {isAuthenticated() ? (
              <>
                <ButtonGroup>
                  <Button
                    variant="ghost"
                    size="icon-lg"
                    className={isSocialSidebarOpen ? 'text-primary!' : ''}
                    onClick={toggleSocialSidebar}
                  >
                    <Users className="w-5! h-5!" />
                  </Button>
                  <NotificationBell />
                </ButtonGroup>
                <UserMenu />
              </>
            ) : (
              <Button onClick={login} disabled={!isInitialised}>
                Login
              </Button>
            )}
          </div>
        </header>
      </div>

      <MobileMenu
        isOpen={isMenuOpen}
        items={visibleNavItems}
        onLinkClick={() => setIsMenuOpen(false)}
      />
    </>
  );
}
