import { useCallback, useEffect, useRef, useState, type ReactNode } from 'react';
import { useOverlay } from '../../context/OverlayContext';
import type { WindowPosition } from '../../context/OverlayContext';

interface OverlayWindowProps {
  windowId: string;
  title: string;
  icon?: string;
  children: ReactNode;
  zIndex: number;
}

export function OverlayWindow({ windowId, title, icon, children, zIndex }: OverlayWindowProps) {
  const { windows, closeWindow, updateWindowPosition, updateWindowSize, bringToFront } = useOverlay();
  const window = windows[windowId];
  const windowRef = useRef<HTMLDivElement>(null);
  const [isDragging, setIsDragging] = useState(false);
  const [isResizing, setIsResizing] = useState(false);
  const [dragOffset, setDragOffset] = useState({ x: 0, y: 0 });
  const [isPinned, setIsPinned] = useState(false);

  const handleMouseDown = useCallback(
    (e: React.MouseEvent) => {
      if ((e.target as HTMLElement).closest('.overlay-window__controls')) return;
      e.preventDefault();
      bringToFront(windowId);
      setIsDragging(true);
      setDragOffset({
        x: e.clientX - window.position.x,
        y: e.clientY - window.position.y,
      });
    },
    [window.position, windowId, bringToFront]
  );

  const handleResizeMouseDown = useCallback(
    (e: React.MouseEvent) => {
      e.preventDefault();
      e.stopPropagation();
      bringToFront(windowId);
      setIsResizing(true);
    },
    [windowId, bringToFront]
  );

  useEffect(() => {
    const handleMouseMove = (e: MouseEvent) => {
      if (isDragging) {
        const newPosition: WindowPosition = {
          x: Math.max(0, Math.min(e.clientX - dragOffset.x, globalThis.innerWidth - 100)),
          y: Math.max(0, Math.min(e.clientY - dragOffset.y, globalThis.innerHeight - 100)),
        };
        updateWindowPosition(windowId, newPosition);
      }

      if (isResizing && windowRef.current) {
        const rect = windowRef.current.getBoundingClientRect();
        const newSize = {
          width: Math.max(e.clientX - rect.left, window.minWidth),
          height: Math.max(e.clientY - rect.top, window.minHeight),
        };
        updateWindowSize(windowId, newSize);
      }
    };

    const handleMouseUp = () => {
      setIsDragging(false);
      setIsResizing(false);
    };

    if (isDragging || isResizing) {
      document.addEventListener('mousemove', handleMouseMove);
      document.addEventListener('mouseup', handleMouseUp);
    }

    return () => {
      document.removeEventListener('mousemove', handleMouseMove);
      document.removeEventListener('mouseup', handleMouseUp);
    };
  }, [isDragging, isResizing, dragOffset, windowId, updateWindowPosition, updateWindowSize, window.minWidth, window.minHeight]);

  if (!window?.isOpen) return null;

  return (
    <div
      ref={windowRef}
      className="overlay-window"
      style={{
        left: window.position.x,
        top: window.position.y,
        width: window.size.width,
        height: window.size.height,
        zIndex,
      }}
      onMouseDown={() => bringToFront(windowId)}
    >
      <div className="overlay-window__header" onMouseDown={handleMouseDown}>
        <div className="overlay-window__title">
          {icon && <span>{icon}</span>}
          {title}
        </div>
        <div className="overlay-window__controls">
          <button
            className={`overlay-window__control-btn overlay-window__control-btn--pin ${isPinned ? 'pinned' : ''}`}
            onClick={() => setIsPinned(!isPinned)}
            title={isPinned ? 'Unpin window' : 'Pin window'}
          >
            📌
          </button>
          <button
            className="overlay-window__control-btn overlay-window__control-btn--close"
            onClick={() => closeWindow(windowId)}
            title="Close window"
          >
            ✕
          </button>
        </div>
      </div>
      <div className="overlay-window__content">{children}</div>
      <div className="overlay-window__resize-handle" onMouseDown={handleResizeMouseDown} />
    </div>
  );
};
