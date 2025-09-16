package ati.limited.cph.ui.dependents

import android.os.Bundle
import android.text.TextUtils
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentDependentsBinding
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DependentsFragment : Fragment(), DependentsAdapter.AccountsListener {

    private lateinit var  binding: FragmentDependentsBinding

    private var dependents: MutableList<Dependents> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        setHasOptionsMenu(true)
        val dependentsViewModel = ViewModelProvider(this)[DependentsViewModel::class.java]

        binding = FragmentDependentsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val photo = R.mipmap.policeman
        val name = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
        val rank = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_RANK)
        binding.apply {
            tvUserName.text = name
            tvUserRoleDep.text = rank
            ivProfilePhoto.let {
                Glide.with(requireContext())
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(R.drawable.ic_menu_camera)
                    .into(it)
            }
        }

        val context = context
        if(context != null){
            val dependentTxt = PrefUtils.init(context).getStringData(PrefUtils.PREF_DEPENDENT_INFO)
            if(!TextUtils.isEmpty(dependentTxt)){
                val turnsType = object : TypeToken<List<Dependents>>() {}.type
                val dependentList = Gson().fromJson<List<Dependents>>(dependentTxt, turnsType)
                if(!dependentList.isNullOrEmpty()){
                    dependents.addAll(dependentList)
                }
            }
        }

        //dummyData()
        setRecyclerView(dependents)

        return root
    }

    private fun setRecyclerView(relative: MutableList<Dependents>) {
        val activity = activity
        if(activity != null){
            val adapter = DependentsAdapter(relative,  activity,this)
            binding.rvDependents.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvDependents.isNestedScrollingEnabled = false
            binding.rvDependents.adapter = adapter
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        menu.clear()
        inflater.inflate(R.menu.add, menu)

        super.onCreateOptionsMenu(menu, inflater)
    }

    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.action_add ->{
                /*val dialog = AddAccountDialogFragment()
                dialog.show(parentFragmentManager, "")*/
                featureError()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onViewClick(dependents: Dependents, pos: Int) {
        val dialog = DependentsDetailsDialogFragment()
        dialog.init(dependents)
        dialog.show(parentFragmentManager, "")
    }

    override fun onSwitchClick(accounts: Dependents, pos: Int) {
        val dialog = SwitchAccountDialogFragment()
        dialog.init(accounts)
        dialog.show(parentFragmentManager, "")
    }

    private fun featureError() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.feature_error)
        builder.setMessage(R.string.feature_error_msg)
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }
}