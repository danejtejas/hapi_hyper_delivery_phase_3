package com.hapihyper.delivery.adapters;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hapihyper.delivery.R;
import com.hapihyper.delivery.object.ItemObj;
import com.hapihyper.delivery.widget.TextViewRaleway;
import com.mazrou.quantityView.QuantityView;

import java.util.ArrayList;


public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemRowHolder> {

    public ArrayList<ItemObj> dataList;
    private Context mContext;
    private RvOnClickListener clickListener;

    public ItemAdapter(Context context, ArrayList<ItemObj> dataList) {
        this.dataList = new ArrayList<>();
        this.dataList.addAll(dataList);
        this.mContext = context;
    }

    @NonNull
    @Override
    public ItemRowHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_item, parent, false);
        return new ItemRowHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemRowHolder holder, final int position) {
        final ItemObj singleItem = dataList.get(position);
        holder.tvItemName.setText(singleItem.getItemName());
        holder.tvItemPrice.setText(mContext.getString(R.string.select_item_price, singleItem.getItemPrice()));

        holder.checkBox.setChecked(singleItem.isItemCheck());
        holder.checkBox.setTag(singleItem);
        holder.linearQuantityView.setVisibility(singleItem.isItemCheck() ? View.VISIBLE : View.GONE);

        holder.checkBox.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                CheckBox cb = (CheckBox) v;
                ItemObj itemObj = (ItemObj) cb.getTag();
                itemObj.setItemCheck(cb.isChecked());
                itemObj.setItemQuantity(Integer.parseInt(holder.quantityView.getText().toString()));
                holder.linearQuantityView.setVisibility(itemObj.isItemCheck() ? View.VISIBLE : View.GONE);
                clickListener.onItemClick(cb.isChecked());
            }
        });

        holder.btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int value = singleItem.getItemQuantity() + 1;
                holder.quantityView.setText(""+value);
            }
        });

        holder.btnSubtract.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (singleItem.getItemQuantity()>0) {
                    int value = singleItem.getItemQuantity() - 1;
                    holder.quantityView.setText(""+value);
                }
            }
        });

        holder.quantityView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s!=null) {
                    singleItem.setItemQuantity(Integer.parseInt(s.toString()));
                    clickListener.onItemClick(true);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        //Log.d("QUANTITY", "onBindViewHolder: "+holder.quantityView.getQuantity());
        /*holder.quantityView.setOnQuantityChangeListener(new QuantityView.OnQuantityChangeListener() {
            @Override
            public void onQuantityChanged(int oldQuantity, int newQuantity, boolean programmatically) {
                singleItem.setItemQuantity(newQuantity);
                clickListener.onItemClick(true);
            }

            @Override
            public void onLimitReached() {

            }
        });*/
    }

    @Override
    public int getItemCount() {
        return (null != dataList ? dataList.size() : 0);
    }

    class ItemRowHolder extends RecyclerView.ViewHolder {
        TextViewRaleway tvItemName, tvItemPrice;
        CheckBox checkBox;
        //EditText quantityView;
        TextView btnSubtract,btnAdd,quantityView;
        LinearLayout linearQuantityView;
        ItemRowHolder(View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            checkBox = itemView.findViewById(R.id.checkItem);
            quantityView = itemView.findViewById(R.id.quantityView_default);
            btnSubtract = itemView.findViewById(R.id.iv_subtract);
            btnAdd = itemView.findViewById(R.id.iv_add);
            linearQuantityView = itemView.findViewById(R.id.linear_quantity_view);
        }
    }

    public interface RvOnClickListener {
        void onItemClick(boolean isChecked);
    }

    public void setOnItemClickListener(RvOnClickListener clickListener) {
        this.clickListener = clickListener;
    }
}
