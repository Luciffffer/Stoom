import {
  InputGroup,
  InputGroupAddon,
  InputGroupInput,
} from '@/components/ui/input-group.tsx';
import { SearchIcon } from 'lucide-react';

interface SocialSearchBarProps {
  placeholder?: string;
  className?: string;
}

export function SocialSearchBar({
  placeholder = 'Search...',
  className,
}: SocialSearchBarProps) {
  return (
    <InputGroup className={className}>
      <InputGroupInput placeholder={placeholder} />
      <InputGroupAddon>
        <SearchIcon />
      </InputGroupAddon>
    </InputGroup>
  );
}
