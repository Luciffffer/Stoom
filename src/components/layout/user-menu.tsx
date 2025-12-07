import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu.tsx';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context';
import { Link } from 'react-router';

export default function UserMenu() {
  const { logout, loggedInUser } = useContext(SecurityContext);

  return (
    <DropdownMenu>
      <DropdownMenuTrigger className="rounded-full focus:outline-none focus-visible:ring-0">
        <Avatar>
          <AvatarImage
            src={loggedInUser?.profile?.avatarUrl}
            alt={`${loggedInUser?.username} avatar`}
          />
          <AvatarFallback>
            {loggedInUser?.username
              .split(' ')
              .map(n => n[0])
              .join('')}
          </AvatarFallback>
        </Avatar>
      </DropdownMenuTrigger>
      <DropdownMenuContent className="w-56" align="end">
        <DropdownMenuLabel> Account</DropdownMenuLabel>
        <DropdownMenuGroup>
          <DropdownMenuItem>
            <Link to={`/profile/${loggedInUser?.id}`}>Profile</Link>
          </DropdownMenuItem>
          <DropdownMenuItem>
            {' '}
            <Link to={`/profile/settings`}>Settings</Link>
          </DropdownMenuItem>
        </DropdownMenuGroup>

        <DropdownMenuSeparator />
        <DropdownMenuItem onClick={logout}>Log out</DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
