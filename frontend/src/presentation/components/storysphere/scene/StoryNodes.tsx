import { memo, useMemo } from 'react';
import { StoryNode } from './StoryNode';
import type { StoryNodeData } from '../types';

type StoryNodesProps = {
  nodes: StoryNodeData[];
  selectedId: string | null;
  onSelect: (node: StoryNodeData) => void;
};

function StoryNodesComponent({ nodes, selectedId, onSelect }: StoryNodesProps) {
  const items = useMemo(() => nodes, [nodes]);

  return (
    <group>
      {items.map((node) => (
        <StoryNode
          key={node.id}
          node={node}
          selected={selectedId === node.id}
          onSelect={onSelect}
        />
      ))}
    </group>
  );
}

export const StoryNodes = memo(StoryNodesComponent);
