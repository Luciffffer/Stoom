import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu.tsx';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context';
import { Link } from 'react-router';
import UserAvatar from '@/components/layout/user-avatar.tsx';

export default function UserMenu() {
  const { logout, loggedInUser } = useContext(SecurityContext);

  return (
    <DropdownMenu>
      <DropdownMenuTrigger className="rounded-full focus:outline-none focus-visible:ring-0">
        <UserAvatar
          username={loggedInUser?.username}
          avatarFrameUrl={loggedInUser?.avatarFrameUrl}
          avatarUrl={loggedInUser?.profile?.avatarUrl}
          size="xs"
        />
      </DropdownMenuTrigger>
      <DropdownMenuContent className="w-56" align="end">
        <DropdownMenuGroup>
          <Link to={`/account`} className="hover:cursor-pointer">
            <DropdownMenuItem>Account</DropdownMenuItem>
          </Link>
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
