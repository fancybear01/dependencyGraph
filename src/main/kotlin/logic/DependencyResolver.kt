package main.kotlin.logic

import main.kotlin.model.PackageInfo

class DependencyResolver(private val pkgs: Map<String, PackageInfo>) {
    fun buildTree(root: String): TreeNode = dfs(root, mutableSetOf(), ArrayDeque())

    private fun dfs(curr: String, visited: MutableSet<String>, stack: ArrayDeque<String>): TreeNode {
        if (stack.contains(curr)) return TreeNode(curr, cycle = true)
        val info = pkgs[curr] ?: return TreeNode(curr)

        stack.addLast(curr)
        val children = info.deps.distinct().map { dep -> dfs(dep, visited, stack) }
        stack.removeLast()
        visited += curr

        return TreeNode(curr, children)
    }
}