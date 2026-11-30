
package com.example.watt2k;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class BillAdapter extends BaseAdapter {

    private final ArrayList<Bill> billList;
    private final LayoutInflater inflater;

    // Constructor
    public BillAdapter(Context context,
                       ArrayList<Bill> billList) {

        this.billList = billList;
        this.inflater = LayoutInflater.from(context);
    }

    // Return total number of bills
    @Override
    public int getCount() {

        return billList.size();
    }

    // Return selected bill
    @Override
    public Bill getItem(int position) {

        return billList.get(position);
    }

    // Return database ID of selected bill
    @Override
    public long getItemId(int position) {

        return billList.get(position).getId();
    }

    // Use stable database IDs
    @Override
    public boolean hasStableIds() {

        return true;
    }

    // Display each bill using item_bill.xml
    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            convertView = inflater.inflate(
                    R.layout.item_bill,
                    parent,
                    false);

            holder = new ViewHolder();

            holder.txtBillMonth =
                    convertView.findViewById(
                            R.id.txtBillMonth);

            holder.txtBillFinalCost =
                    convertView.findViewById(
                            R.id.txtBillFinalCost);

            convertView.setTag(holder);

        } else {

            holder = (ViewHolder) convertView.getTag();
        }

        // Retrieve current bill
        Bill bill = getItem(position);

        // Display billing month
        holder.txtBillMonth.setText(
                bill.getMonth());

        // Display formatted final cost
        holder.txtBillFinalCost.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        bill.getFinalCost()));

        return convertView;
    }

    // Reuse existing item views
    private static class ViewHolder {

        TextView txtBillMonth;
        TextView txtBillFinalCost;
    }
}
