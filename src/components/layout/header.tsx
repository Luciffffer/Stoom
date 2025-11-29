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
        <div className="flex gap-4 items-center">
          <h2 className="font-bold pr-3">Stoom</h2>
          <NavigationMenu>
            <NavigationMenuList className="gap-3 flex">
              <NavigationMenuItem>
                <NavigationMenuLink asChild>
                  <Link to="/">Home</Link>
                </NavigationMenuLink>
              </NavigationMenuItem>
              <NavigationMenuItem>
                <NavigationMenuLink asChild>
                  <Link to="/games">Games</Link>
                </NavigationMenuLink>
              </NavigationMenuItem>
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
