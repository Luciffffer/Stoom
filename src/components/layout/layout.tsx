import { Outlet } from 'react-router';
import { SidebarProvider } from '@/components/ui/sidebar.tsx';
import { SocialSidebar } from '@/components/layout/social/social-sidebar.tsx';
import Header from './header.tsx';
import { SocialDrawer } from '@/components/layout/social/social-drawer.tsx';
import { useIsTablet } from '@/hooks/use-tablet.ts';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

function Layout() {
  const isTablet = useIsTablet();
  const { isAuthenticated } = useContext(SecurityContext);
  const { isSocialSidebarOpen, setSocialSidebarOpen } =
    useContext(LayoutContext);

  // Tablet layout (drawer)
  if (isTablet) {
    return (
      <>
        <Header />
        <main className="pt-[64px]">
          <Outlet />
        </main>

        {/* Show drawer only if authenticated */}
        {isAuthenticated() && <SocialDrawer />}
      </>
    );
  }

  // Desktop layout (sidebar)
  return (
    <SidebarProvider
      open={isSocialSidebarOpen}
      onOpenChange={setSocialSidebarOpen}
    >
      <div className="w-full h-full">
        <Header />
        <main className="h-full pt-[64px]">
          <Outlet />
        </main>
      </div>

      {/* Show sidebar only if authenticated */}
      {isAuthenticated() && <SocialSidebar />}
    </SidebarProvider>
  );
}

export default Layout;
