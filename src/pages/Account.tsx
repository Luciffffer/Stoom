import { useContext } from 'react';

export default function Account() {
  const { loggedInUser } = useContext(SecurityContext);
  return (
    <div className="px-6 mt-9 pb-24">
      <section className="max-w-7xl mx-auto">
        <div className="w-full">
          <div className="py-6">
            <h2 className="font-medium text-4xl text-foreground mb-5">
              {loggedInUser && <span>{loggedInUser.username}'s Account</span>}
            </h2>
          </div>
          <Tabs defaultValue="profile" className="grid grid-cols-13">
            <div className="col-span-13 lg:col-span-3 bg-red h-full">
              <TabsList className="bg-transparent w-full flex-col rounded-none p-0 justify-start h-auto!">
                {tabs.map(tab => (
                  <TabsTrigger
                    key={tab.value}
                    value={tab.value}
                    className="bg-transparent py-5 px-4 min-h-[60px]  min-w-[150px] data-[state=active]:border-primary dark:data-[state=active]:border-primary h-full w-full justify-start rounded-none border-0 border-l-2 border-transparent data-[state=active]:shadow-none"
                  >
                    {tab.name}
                  </TabsTrigger>
                ))}
              </TabsList>
            </div>

            <div className="col-span-13 lg:col-span-10 ">
              {tabs.map(tab => (
                <TabsContent
                  key={tab.value}
                  value={tab.value}
                  className="rounded-xs py-6 lg:p-6"
                >
                  <p className="text-muted-foreground text-sm">{tab.content}</p>
                </TabsContent>
              ))}
            </div>
          </Tabs>
        </div>
      </section>
    </div>
  );
}

import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import Settings from '@/pages/Settings.tsx';
import OrderHistory from '@/components/layout/account/order-history.tsx';
import SecurityContext from '@/context/security/security-context.ts';

const tabs = [
  {
    name: 'Profile',
    value: 'profile',
    content: <Settings marginTopDisabled={true} />,
  },
  {
    name: 'Purchase history',
    value: 'orderhistory',
    content: <OrderHistory />,
  },
];
