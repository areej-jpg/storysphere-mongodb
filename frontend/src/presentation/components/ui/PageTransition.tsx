import { useEffect, useState, type ReactNode } from 'react';
import { useLocation } from 'react-router-dom';

type PageTransitionProps = {
  children: ReactNode;
  className?: string;
};

/**
 * Remounts children on route change with a short enter animation.
 */
export function PageTransition({ children, className = '' }: PageTransitionProps) {
  const location = useLocation();
  const [visible, setVisible] = useState(true);

  useEffect(() => {
    setVisible(false);
    const id = requestAnimationFrame(() => setVisible(true));
    return () => cancelAnimationFrame(id);
  }, [location.pathname]);

  return (
    <div
      key={location.pathname}
      className={[visible ? 'animate-page-enter' : 'opacity-0', className].join(' ')}
    >
      {children}
    </div>
  );
}
