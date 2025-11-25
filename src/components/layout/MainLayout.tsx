import SettingsContainer from "../settings/SettingsContainer.tsx";

interface MainLayoutProps {
    children: React.ReactNode;
}

export default function MainLayout({children}: MainLayoutProps) {

    return (
        <>
            <SettingsContainer/>
            {children}
        </>
    )


}
