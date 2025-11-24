import axios from 'axios'

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL

export async function syncUserWithBackend() {
    const { data } = await axios.post(`${BACKEND_URL}/api/users/sync`, {})
    return data
}