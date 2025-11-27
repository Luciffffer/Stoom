import { Outlet } from 'react-router';
import {SidebarProvider} from "@/components/ui/sidebar.tsx";
import {SocialSidebar} from "@/components/layout/social/social-sidebar.tsx";
import Header from "./header.tsx";
import {SocialDrawer} from "@/components/layout/social/social-drawer.tsx";
import {useIsTablet} from "@/hooks/use-tablet.ts";


function Layout() {
    const isTablet = useIsTablet()

    if(isTablet){
        return (
            <>
                <Header />
                <main>
                    <Outlet />
                </main>
                <SocialDrawer />
            </>
        )
    }

    return (
        <SidebarProvider >
            <div className="w-full">
                <Header />
                <main>
                    <Outlet />
                </main>
            </div>
            <SocialSidebar />
        </SidebarProvider>
    );
}

export default Layout;
