export interface Order {
  orderId?: string;
  userId?: string;
  gameId?: string;
  status: 'PENDING' | 'PAID' | 'FAILED' | 'CANCELED';

  orderPlaced?: string; // ISO datetime

  priceAtPurchase?: number;

  paidAt?: string | null;
  amountPaid?: number | null;
  checkoutSession: string;
}
