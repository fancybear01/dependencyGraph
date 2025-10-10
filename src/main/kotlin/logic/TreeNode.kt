package main.kotlin.logic

data class TreeNode(
    val name: String,
    val children: List<TreeNode> = emptyList(),
    val cycle: Boolean = false
)