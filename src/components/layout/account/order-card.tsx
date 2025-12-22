import type { Order } from '@/model/order.ts';
import { Ban, CheckCircle2, Timer, XCircle } from 'lucide-react';

interface OrderCardProps {
  order: Order;
  onClick: () => void;
}

const STATUS_MAP = {
  PAID: {
    icon: CheckCircle2,
    iconClass: 'text-success',
    textClass: 'text-success',
  },
  FAILED: {
    icon: XCircle,
    iconClass: 'text-destructive',
    textClass: 'text-destructive',
  },
  CANCELED: {
    icon: Ban,
    iconClass: 'text-warning',
    textClass: 'text-warning',
  },
  PENDING: {
    icon: Timer,
    iconClass: 'text-blue-500',
    textClass: 'text-blue-600',
  },
} as const;

export default function OrderCard({ order, onClick }: OrderCardProps) {
  const config = STATUS_MAP[order.status];
  const Icon = config.icon;

  function formatDate(value?: string) {
    return new Intl.DateTimeFormat('en-GB', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(value!));
  }

  return (
    <div
      className="flex item-center justify-between gap-3.5 rounded-lg border px-6 py-4 hover:cursor-pointer hover:bg-secondary transition-all duration-200 ease-in-out"
      onClick={() => onClick && onClick()}
    >
      <div className="flex items-center gap-6 lg:col-span-3">
        <img
          alt={order.gameDescription}
          className="size-18 rounded-md"
          src={order.gameCoverImageUrl}
        />
        <div className="flex flex-col gap-1.5">
          <h4 className="font-medium">{order.gameTitle}</h4>
          <span className="text-muted-foreground">
            {order.gameDescription && (
              <span className="text-muted-foreground">
                {order.gameDescription.length > 50
                  ? order.gameDescription.substring(0, 50) + '…'
                  : order.gameDescription}
              </span>
            )}
          </span>
          <span className="text-muted-foreground">
            {formatDate(order.orderPlaced)}
          </span>
        </div>
      </div>
      <div className="flex items-center gap-2">
        <span className="text-lg font-semibold">
          € {order.status === 'PAID' ? order.amountPaid : order.priceAtPurchase}
        </span>
        <Icon className={`w-6 h-6 ml-4 ${config.iconClass}`} />
      </div>
    </div>
  );
}
