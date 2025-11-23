import styles from "./LoadingMessage.module.scss";
import Spinner from "../spinner/Spinner.tsx";


export default function LoadingMessage() {
    return(
        <div className={styles.wrapper}>
            <Spinner/>
        </div>
    )
}
