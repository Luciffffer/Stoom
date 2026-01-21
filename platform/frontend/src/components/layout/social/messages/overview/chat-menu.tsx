import { SquarePenIcon } from 'lucide-react';
import { SocialSearchBar } from '@/components/layout/social/social-searchbar.tsx';

interface ChatMenuProps {
  activeTab: 'messages' | 'new';
  setActiveTab: (tab: 'messages' | 'new') => void;
  onSearch?: (query: string) => void;
}

export function ChatMenu({ activeTab, setActiveTab, onSearch }: ChatMenuProps) {
  const toggleNew = () => {
    setActiveTab(activeTab === 'new' ? 'messages' : 'new');
  };

  return (
    <div className="flex justify-between items-center gap-3 mb-5">
      {activeTab === 'messages' || activeTab === 'new' ? (
        <SocialSearchBar
          placeholder={
            activeTab === 'messages'
              ? 'Search messages...'
              : 'Search friends...'
          }
          onSearch={onSearch}
        />
      ) : null}

      <div className="relative cursor-pointer" onClick={toggleNew}>
        <SquarePenIcon
          className={`transition ${
            activeTab === 'new' ? 'text-primary' : 'text-muted-foreground'
          }`}
        />
      </div>
    </div>
  );
}
