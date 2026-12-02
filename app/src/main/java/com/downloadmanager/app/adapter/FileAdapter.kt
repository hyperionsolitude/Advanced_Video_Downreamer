package com.downloadmanager.app.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.downloadmanager.app.R
import com.downloadmanager.app.model.DownloadFile
import com.google.android.material.progressindicator.LinearProgressIndicator

@Suppress("UNUSED_PARAMETER")
private fun setupSelectionUi(
    holder: FileAdapter.FileViewHolder,
    getSelectedFiles: () -> Set<String>,
    file: DownloadFile,
) {
    // Selection UI logic placeholder - parameters available for future implementation
}

private fun bindFileTexts(
    holder: FileAdapter.FileViewHolder,
    file: DownloadFile,
    downloadStatus: Map<String, FileAdapter.DownloadStatus>,
) {
    val status = downloadStatus[file.url] ?: FileAdapter.DownloadStatus.PENDING
    val itemContext = holder.itemView.context
    val statusText = when {
        file.isCompletelyDownloaded() -> itemContext.getString(R.string.status_local)
        status == FileAdapter.DownloadStatus.DOWNLOADING ||
            status == FileAdapter.DownloadStatus.STARTED -> itemContext.getString(R.string.status_downloading)
        file.isPartiallyDownloaded() && !file.isCompletelyDownloaded() -> itemContext.getString(R.string.status_paused)
        else -> itemContext.getString(R.string.status_network)
    }
    holder.textViewName.text = itemContext.getString(R.string.file_name_with_status, statusText, file.name)
    when {
        file.isCompletelyDownloaded() -> {
            holder.textViewName.setTextColor(
                ContextCompat.getColor(itemContext, R.color.status_local)
            )
        }
        status == FileAdapter.DownloadStatus.DOWNLOADING ||
            status == FileAdapter.DownloadStatus.STARTED -> {
            holder.textViewName.setTextColor(
                ContextCompat.getColor(itemContext, R.color.status_started)
            )
        }
        file.isPartiallyDownloaded() && !file.isCompletelyDownloaded() -> {
            holder.textViewName.setTextColor(
                ContextCompat.getColor(itemContext, R.color.status_paused)
            )
        }
        else -> {
            holder.textViewName.setTextColor(
                ContextCompat.getColor(itemContext, R.color.status_network)
            )
        }
    }
    holder.textViewUrl.text = file.url
    holder.textViewSize.text = file.size
    holder.textViewType.text = file.type
}

private fun setupCheckbox(
    holder: FileAdapter.FileViewHolder,
    getSelectedFiles: () -> Set<String>,
    file: DownloadFile,
    onFileSelected: (DownloadFile, Boolean) -> Unit,
) {
    val isSelected = getSelectedFiles().contains(file.url)
    holder.checkBox.setOnCheckedChangeListener(null)
    holder.checkBox.isChecked = isSelected
    holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
        holder.itemView.post { onFileSelected(file, isChecked) }
    }
}

private fun setupItemClick(
    holder: FileAdapter.FileViewHolder,
    file: DownloadFile,
    getSelectedFiles: () -> Set<String>,
    onFileSelected: (DownloadFile, Boolean) -> Unit,
) {
    holder.itemView.setOnClickListener {
        val currentState = getSelectedFiles().contains(file.url)
        val newState = !currentState
        onFileSelected(file, newState)
    }
}

private fun bindProgress(
    holder: FileAdapter.FileViewHolder,
    file: DownloadFile,
    downloadProgress: Map<String, Int>,
    percentMin: Int,
    percentMax: Int,
) {
    val progress = downloadProgress[file.url] ?: 0
    if (progress in percentMin..percentMax) {
        holder.progressBar.visibility = View.VISIBLE
        holder.progressBar.progress = progress
        val itemContext = holder.itemView.context
        val colorRes = if (progress == FileAdapter.PROGRESS_ERROR_VALUE) {
            R.color.progress_bar_error
        } else {
            R.color.progress_bar_fill
        }
        holder.progressBar.progressTintList = android.content.res.ColorStateList.valueOf(
            ContextCompat.getColor(itemContext, colorRes)
        )
    } else {
        holder.progressBar.visibility = View.GONE
    }
}

private fun bindStatus(
    holder: FileAdapter.FileViewHolder,
    file: DownloadFile,
    downloadStatus: Map<String, FileAdapter.DownloadStatus>,
) {
    val status = downloadStatus[file.url] ?: FileAdapter.DownloadStatus.PENDING
    when (status) {
        FileAdapter.DownloadStatus.PENDING -> {
            holder.textViewStatus.visibility = View.GONE
        }
        FileAdapter.DownloadStatus.STARTED -> {
            holder.textViewStatus.visibility = View.VISIBLE
            holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_starting)
            holder.textViewStatus.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.status_started)
            )
        }
        FileAdapter.DownloadStatus.DOWNLOADING -> {
            holder.textViewStatus.visibility = View.VISIBLE
            holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_downloading_text)
            holder.textViewStatus.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.status_started)
            )
        }
        FileAdapter.DownloadStatus.PAUSED -> {
            if (file.isCompletelyDownloaded()) {
                holder.textViewStatus.visibility = View.VISIBLE
                holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_complete)
                holder.textViewStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.status_complete)
                )
            } else {
                holder.textViewStatus.visibility = View.VISIBLE
                holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_paused_text)
                holder.textViewStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.status_paused)
                )
            }
        }
        FileAdapter.DownloadStatus.COMPLETE -> {
            holder.textViewStatus.visibility = View.VISIBLE
            holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_complete)
            holder.textViewStatus.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.status_complete)
            )
        }
        FileAdapter.DownloadStatus.FAILED -> {
            holder.textViewStatus.visibility = View.VISIBLE
            holder.textViewStatus.text = holder.itemView.context.getString(R.string.status_failed)
            holder.textViewStatus.setTextColor(
                ContextCompat.getColor(holder.itemView.context, R.color.status_failed)
            )
        }
    }
}

@Suppress("TooManyFunctions")
class FileAdapter(
    private val onFileSelected: (DownloadFile, Boolean) -> Unit,
    private val getSelectedFiles: () -> Set<String>,
) : ListAdapter<DownloadFile, FileAdapter.FileViewHolder>(DiffCallback) {
    private var recyclerView: androidx.recyclerview.widget.RecyclerView? = null

    companion object DiffCallback : DiffUtil.ItemCallback<DownloadFile>() {
        private const val PROGRESS_THROTTLE_MS = 150L
        private const val PERCENT_MIN = 0
        private const val PERCENT_MAX = 100
        private const val UPDATE_THROTTLE_MS = 100L
        const val PROGRESS_ERROR_VALUE = -1

        override fun areItemsTheSame(oldItem: DownloadFile, newItem: DownloadFile): Boolean = oldItem.url == newItem.url

        override fun areContentsTheSame(oldItem: DownloadFile, newItem: DownloadFile): Boolean = oldItem == newItem
    }
    private val downloadProgress = mutableMapOf<String, Int>()
    private val lastProgressUpdate = mutableMapOf<String, Long>()

    private val progressUpdateThrottle = PROGRESS_THROTTLE_MS
    private val progressUpdatePending = mutableSetOf<String>()

    enum class DownloadStatus {
        PENDING,
        STARTED,
        DOWNLOADING,
        PAUSED,
        COMPLETE,
        FAILED,
    }
    private val downloadStatus = mutableMapOf<String, DownloadStatus>()

    class FileViewHolder(itemView: View) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(
            itemView
        ) {
        val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxFile)
        val textViewName: TextView = itemView.findViewById(R.id.textViewFileName)
        val textViewUrl: TextView = itemView.findViewById(R.id.textViewFileUrl)
        val textViewSize: TextView = itemView.findViewById(R.id.textViewFileSize)
        val textViewType: TextView = itemView.findViewById(R.id.textViewFileType)
        val textViewStatus: TextView = itemView.findViewById(R.id.textViewDownloadStatus)
        val progressBar: LinearProgressIndicator = itemView.findViewById(
            R.id.progressBarDownload
        )
    }

    override fun onAttachedToRecyclerView(recyclerView: androidx.recyclerview.widget.RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    override fun onDetachedFromRecyclerView(recyclerView: androidx.recyclerview.widget.RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        this.recyclerView = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = getItem(position)
        setupSelectionUi(holder, getSelectedFiles, file)
        setupCheckbox(holder, getSelectedFiles, file, onFileSelected)
        setupItemClick(holder, file, getSelectedFiles, onFileSelected)
        bindProgress(holder, file, downloadProgress, PERCENT_MIN, PERCENT_MAX)
        bindStatus(holder, file, downloadStatus)
        bindFileTexts(holder, file, downloadStatus)
    }

    fun updateFiles(newFiles: List<DownloadFile>) {
        submitList(newFiles)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun clearProgressAndStatus() {
        downloadProgress.clear()
        downloadStatus.clear()
        lastProgressUpdate.clear()
        progressUpdatePending.clear()
        notifyDataSetChanged()
    }

    private var lastUpdateTime = 0L
    private val updateThrottleMs = UPDATE_THROTTLE_MS

    fun updateSelectionState() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime < updateThrottleMs.toLong()) {
            return
        }
        lastUpdateTime = currentTime
        updateVisibleCheckboxes()
    }

    private fun updateVisibleCheckboxes() {
        val layoutManager = recyclerView?.layoutManager
        if (layoutManager is androidx.recyclerview.widget.LinearLayoutManager) {
            val firstVisible = layoutManager.findFirstVisibleItemPosition()
            val lastVisible = layoutManager.findLastVisibleItemPosition()
            if (firstVisible != -1 && lastVisible != -1) {
                for (i in firstVisible..lastVisible) {
                    updateCheckboxForPosition(i)
                }
            }
        }
    }

    private fun updateCheckboxForPosition(position: Int) {
        val holder = recyclerView?.findViewHolderForAdapterPosition(position)
            as? FileViewHolder
        holder?.let { viewHolder ->
            val file = getItem(position)
            val isSelected = getSelectedFiles().contains(file.url)
            updateCheckboxState(viewHolder, isSelected)
        }
    }

    private fun updateCheckboxState(holder: FileViewHolder, isSelected: Boolean) {
        if (holder.checkBox.isChecked != isSelected) {
            holder.checkBox.setOnCheckedChangeListener(null)
            holder.checkBox.isChecked = isSelected
            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                holder.itemView.post {
                    onFileSelected(getItem(holder.adapterPosition), isChecked)
                }
            }
        }
    }

    fun updateDownloadProgress(url: String, progress: Int) {
        val currentTime = System.currentTimeMillis()
        val lastUpdate = lastProgressUpdate[url] ?: 0L
        downloadProgress[url] = progress
        if (currentTime - lastUpdate > progressUpdateThrottle) {
            updateProgressBarOnly(url, progress)
            lastProgressUpdate[url] = currentTime
        } else {
            progressUpdatePending.add(url)
        }
    }

    private fun updateProgressBarOnly(url: String, progress: Int) {
        recyclerView?.let { rv ->
            updateProgressBarForVisibleItems(rv, url, progress)
        }
    }

    private fun updateProgressBarForVisibleItems(
        recyclerView: androidx.recyclerview.widget.RecyclerView,
        url: String,
        progress: Int,
    ) {
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is androidx.recyclerview.widget.LinearLayoutManager) {
            val firstVisible = layoutManager.findFirstVisibleItemPosition()
            val lastVisible = layoutManager.findLastVisibleItemPosition()
            if (firstVisible != -1 && lastVisible != -1) {
                findAndUpdateProgressBar(recyclerView, url, progress, firstVisible, lastVisible)
            }
        }
    }

    private fun findAndUpdateProgressBar(
        recyclerView: androidx.recyclerview.widget.RecyclerView,
        url: String,
        progress: Int,
        firstVisible: Int,
        lastVisible: Int,
    ) {
        for (i in firstVisible..lastVisible) {
            val file = getItem(i)
            if (file.url == url) {
                val holder = recyclerView.findViewHolderForAdapterPosition(i) as? FileViewHolder
                holder?.let { viewHolder ->
                    updateProgressBarDirectly(viewHolder, progress)
                }
                break
            }
        }
    }

    private fun updateProgressBarDirectly(holder: FileViewHolder, progress: Int) {
        if (progress in PERCENT_MIN..PERCENT_MAX) {
            showProgressBar(holder, progress)
        } else {
            hideProgressBar(holder)
        }
    }

    private fun showProgressBar(holder: FileViewHolder, progress: Int) {
        holder.progressBar.visibility = View.VISIBLE
        holder.progressBar.progress = progress
        val itemContext = holder.itemView.context
        val colorRes = if (progress == PROGRESS_ERROR_VALUE) {
            R.color.progress_bar_error
        } else {
            R.color.progress_bar_fill
        }
        holder.progressBar.progressTintList = android.content.res.ColorStateList.valueOf(
            ContextCompat.getColor(itemContext, colorRes)
        )
    }

    private fun hideProgressBar(holder: FileViewHolder) {
        holder.progressBar.visibility = View.GONE
    }

    fun setDownloadStatus(url: String, status: DownloadStatus) {
        val prev = downloadStatus[url]
        if (prev == status) return
        downloadStatus[url] = status
        val index = currentList.indexOfFirst { it.url == url }
        if (index != -1) {
            notifyItemChanged(index, status)
        }
    }

    fun updateProgressOnly(url: String, progress: Int) {
        downloadProgress[url] = progress
        progressUpdatePending.add(url)
    }

    fun flushProgressUpdates() {
        progressUpdatePending.forEach { url ->
            val progress = downloadProgress[url] ?: 0
            updateProgressBarOnly(url, progress)
        }
        progressUpdatePending.clear()
    }
}
