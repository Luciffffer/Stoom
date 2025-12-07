import {
  useContext,
  useEffect,
  useLayoutEffect,
  useRef,
  useState,
} from 'react';
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from '@/components/ui/tabs.tsx';
import { motion } from 'motion/react';
import { Friends } from '@/components/layout/social/friends/friends.tsx';
import { Messages } from '@/components/layout/social/messages/messages.tsx';
import { LayoutContext } from '@/context/layout/layout-context.tsx';

const tabs = [
  {
    name: 'Friends',
    value: 'friends',
    content: Friends,
  },
  {
    name: 'Messages',
    value: 'messages',
    content: Messages,
  },
];

export function SocialPanel() {
  const { activeConversation } = useContext(LayoutContext);
  const [activeTab, setActiveTab] = useState('friends');

  const tabRefs = useRef<(HTMLButtonElement | null)[]>([]);
  const [underlineStyle, setUnderlineStyle] = useState({ left: 0, width: 0 });

  useEffect(() => {
    if (activeConversation) {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setActiveTab('messages');
    }
  }, [activeConversation]);

  useLayoutEffect(() => {
    const activeIndex = tabs.findIndex(tab => tab.value === activeTab);
    const activeTabElement = tabRefs.current[activeIndex];

    if (activeTabElement) {
      const { offsetLeft, offsetWidth } = activeTabElement;

      setUnderlineStyle({
        left: offsetLeft,
        width: offsetWidth,
      });
    }
  }, [activeTab]);

  return (
    <div className="w-full h-full flex flex-col">
      <Tabs
        value={activeTab}
        onValueChange={setActiveTab}
        className="gap-4 flex flex-col h-full"
      >
        <TabsList className="bg-transparent relative rounded-none border-b p-0 w-full mb-2">
          {tabs.map((tab, index) => (
            <TabsTrigger
              key={tab.value}
              value={tab.value}
              ref={el => {
                tabRefs.current[index] = el;
              }}
              className="bg-transparent dark:data-[state=active]:bg-transparent relative z-10 rounded-none border-0 data-[state=active]:shadow-none   data-[state=active]:!text-primary  mb-3"
            >
              {tab.name}
            </TabsTrigger>
          ))}

          <motion.div
            className="bg-primary absolute bottom-0 z-20 h-0.5 rounded-lg"
            layoutId="underline"
            style={{
              left: underlineStyle.left,
              width: underlineStyle.width,
            }}
            transition={{
              type: 'spring',
              stiffness: 400,
              damping: 40,
            }}
          />
        </TabsList>

        {tabs.map(tab => {
          const ContentComponent = tab.content;
          return (
            <TabsContent
              key={tab.value}
              value={tab.value}
              className="flex-1 h-full max-h-[94%]"
            >
              {ContentComponent && <ContentComponent />}
            </TabsContent>
          );
        })}
      </Tabs>
    </div>
  );
}
