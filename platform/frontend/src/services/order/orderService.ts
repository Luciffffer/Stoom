import api from '@/lib/api.ts';
import type { Order } from '@/model/order.ts';

export async function doesUserOwnGame(gameId: string) {
  const { data } = await api.get<{ owns: boolean }>(
    `/games/${gameId}/ownership`
  );

  return data;
}

export async function getOrderById(orderId: string) {
  const { data: order } = await api.get<Order>(`/orders/${orderId}`);
  return order;
}

export async function createOrder(gameId: string) {
  const { data: newOrder } = await api.post<Order>('/orders', { gameId });
  return newOrder;
}

export async function getOrders() {
  const { data: orders } = await api.get<Order[]>('/orders');
  return orders;
}
