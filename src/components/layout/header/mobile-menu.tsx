import { Link } from 'react-router';

interface MobileMenuProps {
  isOpen: boolean;
  items: Array<{ title: string; href: string }>;
  onLinkClick: () => void;
}

export default function MobileMenu({
  isOpen,
  items,
  onLinkClick,
}: MobileMenuProps) {
  return (
    <>
      <div
        className={`fixed inset-0 bg-background/90 backdrop-blur-md z-40 md:hidden transition-transform duration-300 ease-in-out ${
          isOpen ? 'translate-y-0' : '-translate-y-full'
        }`}
        style={{ top: '64px' }}
      >
        <nav className="flex flex-col items-center justify-center h-full gap-8 px-6">
          {items.map((item, index) => (
            <Link
              key={item.href}
              to={item.href}
              onClick={onLinkClick}
              className="text-2xl font-bold hover:text-primary transition-all duration-200 hover:scale-105"
              style={{
                animation: isOpen
                  ? `slideIn 0.3s ease-out ${index * 0.1}s both`
                  : 'none',
              }}
            >
              {item.title}
            </Link>
          ))}
        </nav>
      </div>

      <style>{`
        @keyframes slideIn {
          from {
            opacity: 0;
            transform: translateY(-20px);
          }
          to {
            opacity: 1;
            transform: translateY(0);
          }
        }
      `}</style>
    </>
  );
}
