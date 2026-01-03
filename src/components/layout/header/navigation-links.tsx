import {
  NavigationMenu,
  NavigationMenuItem,
  NavigationMenuLink,
  NavigationMenuList,
} from '@/components/ui/navigation-menu.tsx';
import { Link, useLocation } from 'react-router';
import { cn } from '@/lib/utils';

interface NavigationLinksProps {
  items: Array<{ title: string; href: string }>;
}

export default function NavigationLinks({ items }: NavigationLinksProps) {
  const location = useLocation();

  const isActive = (href: string) => {
    if (href === '/') {
      return location.pathname === '/';
    }
    return location.pathname.startsWith(href);
  };

  return (
    <NavigationMenu className="hidden md:flex">
      <NavigationMenuList className="gap-3 flex">
        {items.map(item => (
          <NavigationMenuItem key={item.href}>
            <NavigationMenuLink asChild>
              <Link
                to={item.href}
                className={cn(
                  'transition-colors duration-200',
                  isActive(item.href)
                    ? 'text-primary font-medium hover:text-primary'
                    : 'text-muted-foreground hover:text-primary'
                )}
              >
                {item.title}
              </Link>
            </NavigationMenuLink>
          </NavigationMenuItem>
        ))}
      </NavigationMenuList>
    </NavigationMenu>
  );
}
