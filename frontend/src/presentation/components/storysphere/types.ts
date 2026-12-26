export type StoryNodeKind = 'book' | 'movie';

export type StoryNodeData = {
  id: string;
  title: string;
  kind: StoryNodeKind;
  creator: string;
  synopsis: string;
  /** Catalog id for /dashboard/books/:id or /dashboard/movies/:id */
  catalogId?: number;
  /** Unit sphere direction; will be scaled to surface radius */
  position: [number, number, number];
};

export type StorySphereMode = 'preview' | 'full';

export function storyNodePath(node: Pick<StoryNodeData, 'kind' | 'catalogId'>): string | null {
  if (node.catalogId == null) return null;
  return node.kind === 'book'
    ? `/dashboard/books/${node.catalogId}`
    : `/dashboard/movies/${node.catalogId}`;
}
