export interface TreeNode {
  id: number;
  parentId: number;
  children?: TreeNode[];
}

/** 将扁平列表构建为树 */
export function buildTree<T extends TreeNode>(list: T[]): T[] {
  const map = new Map<number, T>();
  list.forEach((item) => map.set(item.id, { ...item, children: [] }));
  const roots: T[] = [];
  map.forEach((node) => {
    if (node.parentId && map.has(node.parentId)) {
      map.get(node.parentId)!.children!.push(node);
    } else {
      roots.push(node);
    }
  });
  const clean = (nodes: T[]) => {
    nodes.forEach((n) => {
      if (n.children && n.children.length === 0) delete n.children;
      else if (n.children) clean(n.children as T[]);
    });
  };
  clean(roots);
  return roots;
}

/** 树转扁平列表 */
export function flattenTree<T extends TreeNode>(tree: T[]): T[] {
  const result: T[] = [];
  const walk = (nodes: T[]) => {
    nodes.forEach((n) => {
      result.push(n);
      if (n.children) walk(n.children as T[]);
    });
  };
  walk(tree);
  return result;
}

/** 收集树中所有 id */
export function collectIds<T extends TreeNode>(tree: T[]): number[] {
  return flattenTree(tree).map((n) => n.id);
}
