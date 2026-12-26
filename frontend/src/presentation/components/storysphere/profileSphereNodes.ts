import { layoutSphereNodes } from './StorySphereViewer';
import type { ProfileSphereNode } from '@domain/profile/types';
import type { StoryNodeData } from './types';

export function profileNodesToStorySphere(nodes: ProfileSphereNode[]): StoryNodeData[] {
  return layoutSphereNodes(nodes.map((node) => ({
    id: `${node.kind.toLowerCase()}-${node.workId}`,
    catalogId: node.workId,
    title: node.title,
    kind: node.kind.toUpperCase() === 'MOVIE' ? 'movie' : 'book',
    creator: node.creator || 'Unknown',
    synopsis: node.synopsis || '',
  })));
}
