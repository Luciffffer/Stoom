import { SquarePenIcon } from 'lucide-react';
import { SocialSearchBar } from '@/components/layout/social/social-searchbar.tsx';

export function ChatMenu() {
  return (
    <div className="flex justify-between items-center gap-3 mb-5">
      <SocialSearchBar placeholder="Search messages..." />

      {/* Add friend toggle */}
      <SquarePenIcon className="cursor-pointer transition text-muted-foreground" />
    </div>
  );
}
