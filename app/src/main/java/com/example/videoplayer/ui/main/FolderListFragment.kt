package com.example.videoplayer.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.videoplayer.R
import com.example.videoplayer.data.manager.ResumeManager
import com.example.videoplayer.databinding.FragmentFolderListBinding
import com.example.videoplayer.ui.MainActivity
import kotlinx.coroutines.launch

class FolderListFragment : Fragment() {
    private var _binding: FragmentFolderListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()

    private val selectFolderLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let { (activity as? MainActivity)?.onFolderSelected(it) }
    }

    private val selectCloudVideosLauncher = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addCloudVideos(uris)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFolderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val adapter = FolderListAdapter(
            onClick = { (activity as? MainActivity)?.navigateToFileList(it) },
            onDelete = { uri ->
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setMessage(getString(R.string.delete_folder_confirm))
                    .setPositiveButton("OK") { _, _ -> viewModel.removeFolder(uri) }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // フォルダ一覧の監視 / Monitor folder list
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.folders.collect { folders ->
                    adapter.submitList(folders)
                }
            }
        }

        binding.btnAddFolder.setOnClickListener {
            selectFolderLauncher.launch(null)
        }

        binding.btnAddSmbFolder.setOnClickListener {
            showAddSmbDialog()
        }

        binding.btnAddCloudVideos.setOnClickListener {
            selectCloudVideosLauncher.launch(arrayOf("video/*"))
        }
    }

    private fun showAddSmbDialog() {
        val dialogBinding = com.example.videoplayer.databinding.DialogAddSmbBinding.inflate(layoutInflater)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.Theme_VideoPlayer_Dialog)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnConnect.setOnClickListener {
            // 全角英数字（日本語IME入力）を半角に正規化 / Normalize full-width characters typed via Japanese IMEs
            val normalize = { s: String -> java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKC).trim() }
            val rawServer = normalize(dialogBinding.etServer.text.toString())
                .removePrefix("smb://")
                .removePrefix("SMB://")
                .trim('/')
            val rawShare = normalize(dialogBinding.etShare.text.toString())
                .replace('\\', '/')
                .trim('/')
            val user = dialogBinding.etUsername.text.toString().trim()
            // パスワードは意図的な前後空白を壊さないようtrimしない / Do not trim password
            val pass = dialogBinding.etPassword.text.toString()

            val isValidServer = rawServer.isNotEmpty() &&
                !rawServer.any { it.isWhitespace() || it in "@/?#" }
            val isValidShare = rawShare.isNotEmpty() &&
                !rawShare.any { it in "@?#" } &&
                !rawShare.split('/').any { it == ".." }

            if (isValidServer && isValidShare) {
                // smb://host[:port]/share/ — 認証情報はURLに含めず暗号化して別保存
                // Credentials stay out of the URL and are stored encrypted separately
                val smbUrl = "smb://$rawServer/$rawShare/"
                viewModel.addSmbFolder(smbUrl, user, pass)
                dialog.dismiss()
            } else {
                android.widget.Toast.makeText(requireContext(), R.string.invalid_smb_path, android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun setupQuickResume() {
        val resumeManager = ResumeManager(requireContext())
        val lastPlayed = resumeManager.getGlobalLastPlayed()
        
        if (lastPlayed != null) {
            val fUri = lastPlayed.first
            val fName = lastPlayed.second
            val vUri = lastPlayed.third
            val pos = lastPlayed.fourth
            
            binding.cardLastPlayed.visibility = View.VISIBLE
            binding.tvLastFileName.text = fName
            
            binding.cardLastPlayed.setOnClickListener {
                val intent = Intent(requireContext(), com.example.videoplayer.ui.player.PlayerActivity::class.java).apply {
                    putExtra("video_uri", Uri.parse(vUri))
                    putExtra("folder_uri", fUri)
                    putExtra("resume_pos", pos)
                }
                startActivity(intent)
            }
        } else {
            binding.cardLastPlayed.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        // 再生画面から戻るたびに「前回の続き」を最新化 / Refresh the "last played" card on every return
        setupQuickResume()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
