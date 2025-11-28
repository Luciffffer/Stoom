import { createContext } from 'react';

export interface LayoutContextType {
  isSocialSidebarOpen: boolean;
  toggleSocialSidebar: () => void;
  setSocialSidebarOpen: (isOpen: boolean) => void;
}

export const LayoutContext = createContext<LayoutContextType>({
  isSocialSidebarOpen: false,
  toggleSocialSidebar: () => {},
  setSocialSidebarOpen: () => {},
});
