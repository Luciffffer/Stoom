import { Bell, Users } from 'lucide-react';
import UserMenu from '@/components/layout/user-menu';
import { Button } from '@/components/ui/button.tsx';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context';
import { ButtonGroup } from '../ui/button-group';
import {
  NavigationMenu,
  NavigationMenuItem,
  NavigationMenuLink,
  NavigationMenuList,
} from '../ui/navigation-menu';
import { Link } from 'react-router';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

export default function Header() {
  const { isAuthenticated, login, isInitialised } = useContext(SecurityContext);
  // return

  const { toggleSocialSidebar, isSocialSidebarOpen } =
    useContext(LayoutContext);

  // return
  return (
    <div className="px-6">
      <header className="flex gap-6 h-16 mx-auto w-full max-w-7xl items-center z-100">
        <div className="flex gap-6 items-center">
          <div className="flex gap-3 items-center">
            <svg
              className="h-7"
              viewBox="0 0 28 60"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M-2.22237e-07 13.7978L5.13014 18.882L13.9203 10.1684L22.7104 18.882L27.8406 13.7978L19.0504 5.09956L19.0657 5.06893L13.9356 4.89819e-05L13.905 4.89833e-05L8.77483 5.06893L8.79014 5.09956L-2.22237e-07 13.7978Z"
                fill="white"
              />
              <path
                d="M27.8406 45.9211L22.7104 40.8369L13.9203 49.5505L5.13015 40.8369L9.31451e-06 45.9211L8.79016 54.6194L8.77484 54.65L13.905 59.7189L13.9356 59.7189L19.0657 54.65L19.0504 54.6194L27.8406 45.9211Z"
                fill="white"
              />
              <path
                d="M12.7411 15.3138L7.65686 20.4439L16.3704 29.2341L7.65686 38.0242L12.7411 43.1543L21.4393 34.3642L21.4699 34.3795L26.5388 29.2494V29.2188L21.4699 24.0886L21.4393 24.1039L12.7411 15.3138Z"
                fill="#42B411"
              />
            </svg>
            <span className="font-semibold pr-3">Stoom</span>
          </div>

          <NavigationMenu>
            <NavigationMenuList className="gap-3 flex">
              <NavigationMenuItem>
                <NavigationMenuLink asChild>
                  <Link to="/">Home</Link>
                </NavigationMenuLink>
              </NavigationMenuItem>
              <NavigationMenuItem>
                <NavigationMenuLink asChild>
                  <Link to="/store">Store</Link>
                </NavigationMenuLink>
              </NavigationMenuItem>
              {isAuthenticated() && (
                <>
                  <NavigationMenuItem>
                    <NavigationMenuLink asChild>
                      <Link to="/library">Library</Link>
                    </NavigationMenuLink>
                  </NavigationMenuItem>
                  <NavigationMenuItem>
                    <NavigationMenuLink asChild>
                      <Link to="/cosmetics">Cosmetics</Link>
                    </NavigationMenuLink>
                  </NavigationMenuItem>
                </>
              )}
            </NavigationMenuList>
          </NavigationMenu>
        </div>
        <div className="flex gap-6 ml-auto items-center">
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
  );
}
