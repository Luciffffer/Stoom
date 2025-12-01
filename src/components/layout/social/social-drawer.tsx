import { useContext } from 'react';
import { Button } from '@/components/ui/button';
import {
  Drawer,
  DrawerContent,
  DrawerFooter,
  DrawerClose,
  DrawerHeader,
  DrawerTitle,
} from '@/components/ui/drawer';
import { SocialPanel } from '@/components/layout/social/social-panel.tsx';
import { LayoutContext } from '@/context/layout/layout-context.tsx';
import { VisuallyHidden } from '@radix-ui/react-visually-hidden';
import { DialogDescription } from '@radix-ui/react-dialog';

export function SocialDrawer() {
  const { isSocialSidebarOpen, setSocialSidebarOpen } =
    useContext(LayoutContext);

  return (
    <Drawer open={isSocialSidebarOpen} onOpenChange={setSocialSidebarOpen}>
      {/* VisuallyHidden to prevent error for screenreader accessibility*/}
      <VisuallyHidden>
        <DrawerHeader>
          <DrawerTitle>Friends & Messages</DrawerTitle>
        </DrawerHeader>
        <DialogDescription>
          This drawer displays friends, messages, and social interactions.
        </DialogDescription>
      </VisuallyHidden>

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
