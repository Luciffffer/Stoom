import axios from 'axios'

export async function syncUserWithBackend() {
    const { data } = await axios.post(`/api/users/sync`, {})
    return data
}