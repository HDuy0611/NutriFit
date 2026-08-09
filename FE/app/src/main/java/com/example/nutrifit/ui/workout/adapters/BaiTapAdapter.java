package com.example.nutrifit.ui.workout.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide; // Import thư viện Glide để load ảnh/GIF
import com.example.nutrifit.R;
import com.example.nutrifit.models.BaiTap;
import com.example.nutrifit.ui.workout.ChiTietBaiTapActivity;

import java.util.List;

public class BaiTapAdapter extends RecyclerView.Adapter<BaiTapAdapter.BaiTapViewHolder> {

    private List<BaiTap> listBaiTap;

    public BaiTapAdapter(List<BaiTap> list) {
        this.listBaiTap = list;
    }

    @NonNull
    @Override
    public BaiTapViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bai_tap, parent, false);
        return new BaiTapViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BaiTapViewHolder holder, int position) {
        BaiTap baiTap = listBaiTap.get(position);
        if (baiTap == null) return;

        holder.tvTenBaiTap.setText(baiTap.getTenBaiTap());
        holder.tvNhomCo.setText("Nhóm cơ: " + baiTap.getNhomCo());

        // DÙNG GLIDE LOAD ẢNH ĐỘNG (GIF) TỪ LINK WEB VÀO IMAGEVIEW
        Glide.with(holder.itemView.getContext())
                .load(baiTap.getHinhAnhUrl())
                .placeholder(R.drawable.ic_fitness)
                .error(R.drawable.ic_fitness)
                .into(holder.imgBaiTap);

        // SỰ KIỆN BẤM VÀO ITEM ĐỂ SANG TRANG CHI TIẾT
        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), ChiTietBaiTapActivity.class);

            // Gói ghém đầy đủ 4 món ăn chơi mang qua trang chi tiết
            intent.putExtra("TEN", baiTap.getTenBaiTap());
            intent.putExtra("CO", baiTap.getNhomCo());
            intent.putExtra("URL", baiTap.getHinhAnhUrl());

            // ĐÂY LÀ DÒNG QUAN TRỌNG ĐỂ TRUYỀN CHỮ TIẾNG VIỆT QUA NÈ:
            intent.putExtra("MOTA", baiTap.getMoTa());

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listBaiTap != null ? listBaiTap.size() : 0;
    }

    public static class BaiTapViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBaiTap;
        TextView tvTenBaiTap, tvNhomCo;

        public BaiTapViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBaiTap = itemView.findViewById(R.id.imgBaiTap);
            tvTenBaiTap = itemView.findViewById(R.id.tvTenBaiTap);
            tvNhomCo = itemView.findViewById(R.id.tvNhomCo);
        }
    }
}