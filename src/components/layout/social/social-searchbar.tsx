import {
  InputGroup,
  InputGroupAddon,
  InputGroupInput,
} from '@/components/ui/input-group.tsx';
import { SearchIcon } from 'lucide-react';
import { useEffect, useState } from 'react';

interface SocialSearchBarProps {
  placeholder?: string;
  className?: string;
  onSearch?: (searchTerm: string) => void;
  onDebouncedSearch?: (searchTerm: string) => void;
  debounceDelay?: number;
}

export function SocialSearchBar({
  placeholder = 'Search...',
  className,
  onSearch,
  onDebouncedSearch,
  debounceDelay = 500,
}: SocialSearchBarProps) {
  const [searchTerm, setSearchTerm] = useState('');

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value;

    setSearchTerm(value);

    if (onSearch) {
      onSearch(value);
    }
  };

  useEffect(() => {
    if (onDebouncedSearch) {
      const timer = setTimeout(() => {
        onDebouncedSearch(searchTerm);
      }, debounceDelay);

      // Clean up the previous timer on every re-render/keystroke
      return () => {
        clearTimeout(timer);
      };
    }
  }, [searchTerm, onDebouncedSearch, debounceDelay]);

  return (
    <InputGroup className={className}>
      <InputGroupInput
        placeholder={placeholder}
        onChange={handleInputChange}
        value={searchTerm} // Controlled input
      />
      <InputGroupAddon>
        <SearchIcon />
      </InputGroupAddon>
    </InputGroup>
  );
}
