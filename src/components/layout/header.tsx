import { Bell, Users, Menu, X } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context';
import { ButtonGroup } from '@/components/ui/button-group';
import {
  NavigationMenu,
  NavigationMenuItem,
  NavigationMenuLink,
  NavigationMenuList,
} from '@/components/ui/navigation-menu';
import { Link } from 'react-router';
import { LayoutContext } from '@/context/layout/layout-context';
import UserMenu from '@/components/layout/user-menu';

export default function Header() {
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

  const handleLinkClick = () => {
    setIsMenuOpen(false);
  };

  return (
    <>
      <div className="fixed top-0 left-0 right-0 px-6 z-50  backdrop-blur-md">
        <header className="flex gap-4 h-16 mx-auto w-full max-w-7xl items-center">
          <div className="flex gap-4 items-center">
            <Link
              to="/"
              className="flex gap-3 items-center hover:opacity-80 transition-opacity"
            >
              <svg
                className="h-7"
                viewBox="0 0 28 60"
                fill="none"
                xmlns="http://www.w3.org/2000/svg"
              >
                <path
                  d="M-2.22237e-07 13.7978L5.13014 18.882L13.9203 10.1684L22.7104 18.882L27.8406 13.7978L19.0504 5.09956L19.0657 5.06893L13.9356 4.89819e-05L13.905 4.89833e-05L8.77483 5.06893L8.79014 5.09956L-2.22237e-07 13.7978Z"
                  fill="currentColor"
                />
                <path
                  d="M27.8406 45.9211L22.7104 40.8369L13.9203 49.5505L5.13015 40.8369L9.31451e-06 45.9211L8.79016 54.6194L8.77484 54.65L13.905 59.7189L13.9356 59.7189L19.0657 54.65L19.0504 54.6194L27.8406 45.9211Z"
                  fill="currentColor"
                />
                <path
                  d="M12.7411 15.3138L7.65686 20.4439L16.3704 29.2341L7.65686 38.0242L12.7411 43.1543L21.4393 34.3642L21.4699 34.3795L26.5388 29.2494V29.2188L21.4699 24.0886L21.4393 24.1039L12.7411 15.3138Z"
                  fill="#42B411"
                />
              </svg>
              <span className="font-semibold pr-3">Stoom</span>
            </Link>

            {/* Desktop Navigation */}
            <NavigationMenu className="hidden md:flex">
              <NavigationMenuList className="gap-3 flex">
                {visibleNavItems.map(item => (
                  <NavigationMenuItem key={item.href}>
                    <NavigationMenuLink asChild>
                      <Link to={item.href}>{item.title}</Link>
                    </NavigationMenuLink>
                  </NavigationMenuItem>
                ))}
              </NavigationMenuList>
            </NavigationMenu>

            {/* Mobile Menu Toggle */}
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

          {/* Right side - Always visible */}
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
                  <Button variant="ghost" size="icon-lg">
                    <Bell className="w-5! h-5!" />
                  </Button>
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

      {/* Full Screen Mobile Menu */}
      <div
        className={`fixed inset-0 bg-background/70 backdrop-blur-md z-40 md:hidden transition-transform duration-300 ease-in-out ${
          isMenuOpen ? 'translate-y-0' : '-translate-y-full'
        }`}
        style={{ top: '64px' }}
      >
        <nav className="flex flex-col items-center justify-center h-full gap-8 px-6">
          {visibleNavItems.map((item, index) => (
            <Link
              key={item.href}
              to={item.href}
              onClick={handleLinkClick}
              className="text-xl font-bold hover:text-primary transition-all duration-200 hover:scale-104"
              style={{
                animation: isMenuOpen
                  ? `slideIn 0.3s ease-out ${index * 0.1}s both`
                  : 'none',
              }}
            >
              {item.title}
            </Link>
          ))}
        </nav>
      </div>

      <style>{`
        @keyframes slideIn {
          from {
            opacity: 0;
            transform: translateY(-20px);
          }
          to {
            opacity: 1;
            transform: translateY(0);
          }
        }
      `}</style>
    </>
  );
}
