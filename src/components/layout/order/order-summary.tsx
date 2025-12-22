import type { Game } from '@/model/game.ts';
import type { Order } from '@/model/order.ts';

interface OrderSummaryProps {
  game: Game;
  order?: Order;
}

export default function OrderSummary({ game, order }: OrderSummaryProps) {
  const orderDate = order?.orderPlaced ? new Date(order.orderPlaced) : null;

  const formattedDate = orderDate
    ? new Intl.DateTimeFormat('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
      }).format(orderDate)
    : null;

  return (
    <>
      <div className="flex flex-col gap-2 text-center sm:text-left">
        <h2 className="text-2xl font-semibold">Order summary</h2>
      </div>
      <div className="flex gap-6 rounded-md border p-6 max-lg:flex-col lg:items-start">
        {order && order.status !== 'PENDING' && (
          <>
            <div className="flex grow flex-col gap-2 font-medium lg:border-r lg:pr-6">
              <p className="text-muted-foreground">Order Date</p>
              <p className="text-xs">{formattedDate}</p>
            </div>

            <div className="flex grow flex-col gap-2 font-medium lg:border-r lg:pr-6">
              <p className="text-muted-foreground">Order ID</p>
              <p className="text-xs">{order.orderId}</p>
            </div>
          </>
        )}

        <div className="flex grow flex-col gap-2 font-medium">
          <p className="text-muted-foreground">Payment Provider</p>
          <img
            alt="stripe"
            className="w-6.5"
            src="https://hostbillapp.com/appstore/payment_stripe/images/thumbnails/m_logo.png"
          />
        </div>
      </div>
      <div className="space-y-6 ">
        <div className="flex item-center justify-between gap-3.5 rounded-lg border px-6 py-4 flex-col md:flex-row">
          <div className="flex items-center gap-6 lg:col-span-3 flex-col md:flex-row md:items-start ">
            <img
              alt={game.gameSpecs.description}
              className="size-18 rounded-md object-cover"
              src={game.gameSpecs.coverImageUrl}
            />
            <div className="flex flex-col gap-1.5">
              <h4 className="font-medium">{game.gameSpecs.title}</h4>
              <span className="text-muted-foreground">
                {game.gameSpecs.description.length > 50
                  ? game.gameSpecs.description.substring(0, 50) + '…'
                  : game.gameSpecs.description}
              </span>
            </div>
          </div>
          <div className="flex items-center">
            <span className="text-lg font-semibold text-nowrap">
              € {game.gameSpecs.price}
            </span>
          </div>
        </div>
      </div>
    </>
  );
}
