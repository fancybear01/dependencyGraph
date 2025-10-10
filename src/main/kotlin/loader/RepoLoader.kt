package main.kotlin.loader

import main.kotlin.model.PackageInfo

interface RepoLoader {
    fun load(): Map<String, PackageInfo>
}