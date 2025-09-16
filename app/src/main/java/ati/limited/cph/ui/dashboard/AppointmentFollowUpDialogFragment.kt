package ati.limited.cph.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentFollowUpBinding
import ati.limited.cph.model.DummyAppointment

class AppointmentFollowUpDialogFragment : DialogFragment() {

    private lateinit var binding: DialogFragmentFollowUpBinding

    private var dummyAppointment: MutableList<DummyAppointment> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DialogFragmentFollowUpBinding.inflate(inflater, container, false)

        binding.apply {

            /*btnCancel.setOnClickListener {
                dismiss()
            }*/

            btnClose.setOnClickListener {
                dismiss()
            }
        }

        dummyData()

        setRecyclerViewFollowup(dummyAppointment)

        return binding.root
    }

    private fun dummyData() {
        dummyAppointment.add(DummyAppointment("12 Jan, 2023", "Cardiology","",0,123000, "ARMAN AL MASUD","", "",  "", "","","Evening", 0,  "",0, ""))
        dummyAppointment.add(DummyAppointment("20 Jan, 2023",  "Gynecology","",1,123000, "Mrs. Ramisa Binte Masud","", "",  "", "","","Morning", 0,  "", 0,""))
        dummyAppointment.add(DummyAppointment("14 Feb, 2023",  "Cardiology","",1,123000, "Mst. Khadija Begum","", "",  "", "","","Evening", 0, "", 0,""))
        dummyAppointment.add(DummyAppointment("17 Feb, 2023", "Gynecology","",1,123000, "Mrs. Rehana Begum","", "",  "", "","","Evening", 0, "", 0,""))

        dummyAppointment.add(DummyAppointment("12 Nov, 2022", "Cardiology","",0,123000, "ARMAN AL MASUD","", "",  "", "","","Evening", 1,  "",1,""))
        dummyAppointment.add(DummyAppointment("14 Oct, 2022",  "Gynecology","",1,123000, "Mrs. Ramisa Binte Masud","", "",  "", "","","Morning", 1,  "", 1,""))
        dummyAppointment.add(DummyAppointment("10 Oct, 2022",  "Cardiology","",1,123000, "Mst. Khadija Begum","", "",  "", "","","Evening", 1, "",1 ,""))
        dummyAppointment.add(DummyAppointment("7 Aug, 2022", "Gynecology","",1,123000, "Mrs. Rehana Begum","", "",  "", "","","Evening", 1, "",1, ""))
    }

    private fun setRecyclerViewFollowup(dummyAppointments: MutableList<DummyAppointment>) {
        val activity = activity
        if(activity != null){
            val adapter = AppointmentFollowupAdapter(dummyAppointments, activity)
            binding.rvFollowUp.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvFollowUp.isNestedScrollingEnabled = false
            binding.rvFollowUp.adapter = adapter
        }
    }


}