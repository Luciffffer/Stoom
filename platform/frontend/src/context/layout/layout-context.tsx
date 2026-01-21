import { createContext } from 'react';

export interface LayoutContextType {
  isSocialSidebarOpen: boolean;
  toggleSocialSidebar: () => void;
  setSocialSidebarOpen: (isOpen: boolean) => void;

  activeConversation: string | null;
  openConversation: (conversationId: string) => void;
  closeConversation: () => void;
}

export const LayoutContext = createContext<LayoutContextType>({
  isSocialSidebarOpen: false,
  toggleSocialSidebar: () => {},
  setSocialSidebarOpen: () => {},

  activeConversation: null,
  openConversation: () => {},
  closeConversation: () => {},
});
