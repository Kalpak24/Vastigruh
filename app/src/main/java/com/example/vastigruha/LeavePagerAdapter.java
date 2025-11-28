package com.example.vastigruha;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class LeavePagerAdapter extends FragmentStateAdapter {

    public LeavePagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new PendingFragment();
            case 1: return new AcceptFragment();
            case 2: return new RejectFragment();
            default: return new PendingFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
