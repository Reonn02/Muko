package org.example.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import java.awt.KeyboardFocusManager
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetDropEvent
import java.awt.datatransfer.DataFlavor
import java.io.File
import java.awt.Component
import java.awt.Container

actual fun Modifier.onDesktopExternalDrag(onDrop: (List<String>) -> Unit): Modifier = this

private fun attachDropTargetRecursively(
    component: Component, 
    dropTarget: DropTarget, 
    targets: MutableList<Pair<Component, DropTarget?>>
) {
    targets.add(component to component.dropTarget)
    component.dropTarget = dropTarget
    if (component is Container) {
        for (child in component.components) {
            attachDropTargetRecursively(child, dropTarget, targets)
        }
    }
}

@Composable
actual fun DesktopDragDropHandler(onDrop: (List<String>) -> Unit) {
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val targets = mutableListOf<Pair<Component, DropTarget?>>()
        try {
            var attached = false
            val dropTarget = object : DropTarget() {
                @Synchronized
                override fun dragEnter(evt: java.awt.dnd.DropTargetDragEvent) {
                    evt.acceptDrag(java.awt.dnd.DnDConstants.ACTION_COPY)
                }

                @Synchronized
                override fun dragOver(evt: java.awt.dnd.DropTargetDragEvent) {
                    evt.acceptDrag(java.awt.dnd.DnDConstants.ACTION_COPY)
                }

                @Synchronized
                override fun drop(evt: DropTargetDropEvent) {
                    try {
                        evt.acceptDrop(java.awt.dnd.DnDConstants.ACTION_COPY)
                        val droppedFiles = evt.transferable.getTransferData(DataFlavor.javaFileListFlavor) as? List<*>
                        val files = droppedFiles?.filterIsInstance<File>()
                        if (files != null && files.isNotEmpty()) {
                            onDrop(files.map { "file:///" + it.absolutePath.replace("\\\\", "/") })
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            while (!attached) {
                val windows = java.awt.Window.getWindows()
                for (window in windows) {
                    if (window.isVisible) {
                        attachDropTargetRecursively(window, dropTarget, targets)
                        attached = true
                    }
                }
                if (!attached) {
                    kotlinx.coroutines.delay(100)
                }
            }
            
            kotlinx.coroutines.awaitCancellation()
        } finally {
            targets.forEach { (comp, previous) ->
                comp.dropTarget = previous
            }
        }
    }
}
