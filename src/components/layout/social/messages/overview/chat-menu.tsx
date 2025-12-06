import { SquarePenIcon } from 'lucide-react';
import { SocialSearchBar } from '@/components/layout/social/social-searchbar.tsx';

interface ChatMenuProps {
  activeTab: 'messages' | 'new';
  setActiveTab: (tab: 'messages' | 'new') => void;
}

export function ChatMenu({ activeTab, setActiveTab }: ChatMenuProps) {
  const toggleNew = () => {
    setActiveTab(activeTab === 'new' ? 'messages' : 'new');
  };

  return (
    <div className="flex justify-between items-center gap-3 mb-5">
      <SocialSearchBar
        placeholder={
          activeTab === 'new' ? 'Search friends...' : 'Search messages...'
        }
      />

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
