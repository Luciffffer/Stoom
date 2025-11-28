import { LayoutContext } from '@/context/layout/layout-context.tsx';
import { type PropsWithChildren, useEffect, useState } from 'react';

const SIDEBAR_STORAGE_KEY = 'social-sidebar-open';

export default function LayoutContextProvider({ children }: PropsWithChildren) {
  const initialValue = localStorage.getItem(SIDEBAR_STORAGE_KEY) !== 'false';

  const [isSocialSidebarOpen, setIsSocialSidebarOpen] =
    useState<boolean>(initialValue);

  useEffect(() => {
    localStorage.setItem(SIDEBAR_STORAGE_KEY, String(isSocialSidebarOpen));
  }, [isSocialSidebarOpen]);

  const toggleSocialSidebar = () => {
    setIsSocialSidebarOpen(prev => !prev);
  };

  return (
    <LayoutContext.Provider
      value={{
        isSocialSidebarOpen,
        toggleSocialSidebar,
        setSocialSidebarOpen: setIsSocialSidebarOpen,
      }}
    >
      {children}
    </LayoutContext.Provider>
  );
}
