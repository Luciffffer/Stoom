import SettingsContainer from "../settings/SettingsContainer.tsx";
import ParallaxBG from "./ParallaxBg.tsx";

interface MainLayoutProps {
    children: React.ReactNode;
}

export default function MainLayout({children}: MainLayoutProps) {

    return (
        <>
            <SettingsContainer/>
            {children}
            <ParallaxBG />
        </>
    )


}
