import { useContext } from 'react';
import { Button } from '@/components/ui/button';
import {
  Drawer,
  DrawerContent,
  DrawerFooter,
  DrawerClose,
} from '@/components/ui/drawer';
import { SocialPanel } from '@/components/layout/social/social-panel.tsx';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

export function SocialDrawer() {
  const { isSocialSidebarOpen, setSocialSidebarOpen } =
    useContext(LayoutContext);

  return (
    <Drawer open={isSocialSidebarOpen} onOpenChange={setSocialSidebarOpen}>
      <DrawerContent className={`h-full !max-h-[92%]`}>
        <div className="pt-7 px-10">
          <SocialPanel />
        </div>

        <DrawerFooter className="pt-2">
          <DrawerClose asChild>
            <Button variant="outline">Close</Button>
          </DrawerClose>
        </DrawerFooter>
      </DrawerContent>
    </Drawer>
  );
}
