package main.kotlin.logic

class TreePrinter(
    private val ascii: Boolean,
    filter: String?
) {
    private val needle = filter?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

    fun print(root: TreeNode): String {
        val node = if (needle == null) root else prune(root)
        val sb = StringBuilder()
        render(node, "", true, sb)
        return sb.toString()
    }

    private fun prune(node: TreeNode): TreeNode {
        val kept = node.children.map { prune(it) }.filter { shouldKeep(it) }
        val keepSelf = node.cycle || node.name.lowercase().contains(needle!!) || kept.isNotEmpty()
        return if (keepSelf) node.copy(children = kept) else TreeNode(node.name) // отфильтруется выше
    }

    private fun shouldKeep(n: TreeNode): Boolean {
        if (needle == null) return true
        if (n.cycle) return true
        if (n.name.lowercase().contains(needle)) return true
        return n.children.any { shouldKeep(it) }
    }

    private fun render(node: TreeNode, prefix: String, isLast: Boolean, sb: StringBuilder) {
        val tee = if (ascii) "+-- " else "├── "
        val ell = if (ascii) "`-- " else "└── "
        val bar = if (ascii) "|   " else "│   "
        val spc = "    "

        val branch = if (prefix.isEmpty()) "" else if (isLast) ell else tee
        sb.append(prefix).append(branch).append(node.name)
        if (node.cycle) sb.append(" (cycle)")
        sb.append('\n')

        val nextPrefix = prefix + if (prefix.isEmpty()) "" else if (isLast) spc else bar
        val last = node.children.lastIndex
        node.children.forEachIndexed { i, ch -> render(ch, nextPrefix, i == last, sb) }
    }
}
