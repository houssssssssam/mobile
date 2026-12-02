package com.hybridfit.app.fragments;

import androidx.fragment.app.Fragment;

import com.hybridfit.app.HybridFitApp;
import com.hybridfit.app.activities.MainActivity;
import com.hybridfit.app.database.HybridFitRepository;

/** Accès commun au repository et à la navigation entre onglets. */
public abstract class BaseFragment extends Fragment {

    protected HybridFitRepository repo() {
        return ((HybridFitApp) requireActivity().getApplication()).getRepository();
    }

    protected void goToTab(int menuId) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).selectTab(menuId);
    }
}
