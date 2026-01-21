import { Sidebar, SidebarContent } from '@/components/ui/sidebar';
import { SocialPanel } from '@/components/layout/social/social-panel.tsx';

export function SocialSidebar() {
  return (
    <Sidebar
      side={'right'}
      variant="floating"
      collapsible="offcanvas"
      className="z-100"
    >
      <SidebarContent className="py-5 px-7 mt-2">
        <SocialPanel />
      </SidebarContent>
    </Sidebar>
  );
}
