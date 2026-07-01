package com.Sjshi763.old.phone.see

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.Sjshi763.old.phone.see.databinding.FragmentFirstBinding

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonFirst.setOnClickListener {
            // 启动定时任务
            DailyNoteWorker.enqueue(requireContext())
            
            // 示例：提示用户设置 Cookie (实际项目中应有专门的输入框)
            val prefs = requireContext().getSharedPreferences("mihoyo_prefs", android.content.Context.MODE_PRIVATE)
            if (prefs.getString("cookie", "").isNullOrEmpty()) {
                // 仅作演示：在这里你可以引导用户去输入 Cookie
                // prefs.edit().putString("cookie", "YOUR_COOKIE_HERE").apply()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}