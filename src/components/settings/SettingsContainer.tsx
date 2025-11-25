import { FiVolume2, FiVolumeX } from "react-icons/fi";
import styles from "./SettingsContainer.module.scss";
import {useSettingsStore} from "../../stores/useSettingsStore.ts";

export default function SettingsContainer() {
    const soundEnabled = useSettingsStore((s) => s.soundEnabled);
    const toggleSound = useSettingsStore((s) => s.toggleSound);

    return (
        <div className={styles.settingsContainer}>
            <button className={styles.audioToggle} onClick={toggleSound}>
                {soundEnabled ? <FiVolume2 size={28} /> : <FiVolumeX size={28} />}
            </button>
        </div>
    );
}
