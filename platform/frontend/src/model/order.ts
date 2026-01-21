export interface Order {
  orderId?: string;
  userId?: string;
  gameId?: string;
  gameTitle?: string;
  gameCoverImageUrl?: string;
  gameDescription?: string;

  status: 'PENDING' | 'PAID' | 'FAILED' | 'CANCELED';
  orderPlaced?: string; // ISO datetime
  priceAtPurchase?: number;
  paidAt?: string | null;
  amountPaid?: number | null;
  checkoutSession: string;
}
