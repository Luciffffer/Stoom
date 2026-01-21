import axios from 'axios';
import api from '@/lib/api.ts';

export function addAccessTokenToAuthHeader(token: string | undefined) {
  if (token) {
    console.log('adding token to header');
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
  } else {
    console.log('removing token from header');
    removeAccessTokenFromAuthHeader();
  }
}

export function removeAccessTokenFromAuthHeader() {
  delete axios.defaults.headers.common['Authorization'];
  delete api.defaults.headers.common['Authorization'];
}
