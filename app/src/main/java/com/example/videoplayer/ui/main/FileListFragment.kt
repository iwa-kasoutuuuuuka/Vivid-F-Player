package com.example.videoplayer.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.videoplayer.R
import com.example.videoplayer.data.manager.ResumeManager
import com.example.videoplayer.data.model.VideoSortOrder
import com.example.videoplayer.databinding.FragmentFileListBinding
import com.example.videoplayer.ui.player.PlayerActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FileListFragment : Fragment() {
    private var _binding: FragmentFileListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()
    private lateinit var adapter: FileListAdapter
    private var shouldScrollToTop = false
    private var sortDialog: AlertDialog? = null

    companion object {
        fun newInstance(uri: Uri) = FileListFragment().apply {
            arguments = Bundle().apply {
                putParcelable("folder_uri", uri)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFileListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val folderUri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("folder_uri", Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable<Uri>("folder_uri")
        } ?: return
        viewModel.setFolder(folderUri)

        adapter = FileListAdapter(viewLifecycleOwner.lifecycleScope) { videoFile ->
            val intent = Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra("video_uri", videoFile.uri)
                putExtra("folder_uri", folderUri.toString())
                val resumeManager = ResumeManager(requireContext())
                if (resumeManager.getLastFileName(folderUri.toString()) == videoFile.name) {
                    putExtra("resume_pos", resumeManager.getLastPosition(folderUri.toString()))
                }
            }
            startActivity(intent)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.setItemViewCacheSize(20)

        binding.tvFolderName.text = if (folderUri.scheme == com.example.videoplayer.data.repository.CloudVideoRepository.CLOUD_SCHEME) {
            getString(R.string.cloud_folder_name)
        } else {
            folderUri.lastPathSegment
        }
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        binding.btnSort.setOnClickListener {
            showSortDialog()
        }
        binding.btnSettings.setOnClickListener {
            SettingsBottomSheet().show(parentFragmentManager, "settings")
        }

        // 動画一覧の監視 / Monitor video files
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.videoFiles.collectLatest { files ->
                    val scrollToTop = shouldScrollToTop
                    shouldScrollToTop = false
                    adapter.submitList(files) {
                        if (scrollToTop && _binding != null) {
                            binding.recyclerView.scrollToPosition(0)
                        }
                    }
                }
            }
        }
    }

    private fun showSortDialog() {
        val options = VideoSortOrder.entries
        val labels = options.map { order ->
            when (order) {
                VideoSortOrder.NAME_ASC -> getString(R.string.sort_name_asc)
                VideoSortOrder.NAME_DESC -> getString(R.string.sort_name_desc)
                VideoSortOrder.DATE_DESC -> getString(R.string.sort_date_desc)
                VideoSortOrder.DATE_ASC -> getString(R.string.sort_date_asc)
                VideoSortOrder.SIZE_DESC -> getString(R.string.sort_size_desc)
                VideoSortOrder.SIZE_ASC -> getString(R.string.sort_size_asc)
            }
        }.toTypedArray()

        val currentIndex = options.indexOf(viewModel.sortOrder.value).coerceAtLeast(0)

        sortDialog?.dismiss()
        sortDialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.sort_files)
            .setSingleChoiceItems(labels, currentIndex) { dialog, which ->
                val selected = options[which]
                if (selected != viewModel.sortOrder.value) {
                    shouldScrollToTop = true
                    viewModel.setSortOrder(selected)
                }
                dialog.dismiss()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .setOnDismissListener { sortDialog = null }
            .show()
    }

    override fun onResume() {
        super.onResume()
        // 再生画面から戻った時に進捗バーと未視聴バッジのみを軽量更新（サムネイルは再描画しない）
        // Lightweight partial refresh of progress/unwatched badge without rebinding thumbnails
        if (::adapter.isInitialized) adapter.refreshProgress()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sortDialog?.dismiss()
        sortDialog = null
        _binding = null
    }
}
