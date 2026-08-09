package com.example.nutrifit.ui.workout.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nutrifit.R;
import com.example.nutrifit.api.ApiService;
import com.example.nutrifit.api.RetrofitClient;
import com.example.nutrifit.models.LichTapModel;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LichTapAdapter extends RecyclerView.Adapter<LichTapAdapter.LichTapViewHolder> {

    private List<LichTapModel> mListLichTap;

    public LichTapAdapter(List<LichTapModel> mListLichTap) {
        this.mListLichTap = mListLichTap;
    }

    @NonNull
    @Override
    public LichTapViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lich_tap, parent, false);
        return new LichTapViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LichTapViewHolder holder, int position) {
        LichTapModel item = mListLichTap.get(position);

        // FIX LỖI 2: Lấy Context ngay từ đầu bọc lại xài cho an toàn
        Context context = holder.itemView.getContext();

        holder.tvGioTap.setText(item.getGioTap());
        holder.tvTenBaiTap.setText(item.getTenBaiTap());
        holder.tvMoTa.setText(item.getMoTa());

        // Xử lý Click nút Xóa
        holder.imgDelete.setOnClickListener(v -> {
            // FIX LỖI 3: Lấy vị trí thời gian thực tế của bài tập, chống xóa nhầm
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;

            new AlertDialog.Builder(context)
                    .setTitle("Xóa bài tập")
                    .setMessage("Mày có chắc muốn xóa bài '" + item.getTenBaiTap() + "' khỏi lịch hôm nay không?")
                    .setPositiveButton("Xóa luôn", (dialog, which) -> {

                        ApiService apiService = RetrofitClient.getApiService();
                        apiService.deleteLichTap(item.getIdChiTiet()).enqueue(new Callback<JsonObject>() {
                            @Override
                            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(context, "Đã xóa thành công!", Toast.LENGTH_SHORT).show();

                                    // Xóa Data và cập nhật lại giao diện RecyclerView
                                    mListLichTap.remove(currentPosition);
                                    notifyItemRemoved(currentPosition);
                                } else {
                                    Toast.makeText(context, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<JsonObject> call, Throwable t) {
                                Toast.makeText(context, "Lỗi mạng", Toast.LENGTH_SHORT).show();
                            }
                        });

                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        if (mListLichTap != null) {
            return mListLichTap.size();
        }
        return 0;
    }

    public class LichTapViewHolder extends RecyclerView.ViewHolder {
        TextView tvGioTap, tvTenBaiTap, tvMoTa;

        // FIX LỖI 1: Khai báo imgDelete vào đây để nó không báo đỏ
        ImageView imgDelete;

        public LichTapViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGioTap = itemView.findViewById(R.id.tvGioTap);
            tvTenBaiTap = itemView.findViewById(R.id.tvTenBaiTap);
            tvMoTa = itemView.findViewById(R.id.tvMoTa);

            // Ánh xạ id ở đây luôn
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}