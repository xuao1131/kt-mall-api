package com.ktjiaoyu.ktmall.dao.impl;

import com.ktjiaoyu.ktmall.dao.AddressDao;
import com.ktjiaoyu.ktmall.dao.BaseDao;
import com.ktjiaoyu.ktmall.entity.enums.Address;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AddressDaoImpl extends BaseDao implements AddressDao {

    @Override
    public List<Address> findByUserId(String userId) {
        String sql = "SELECT * FROM kt_user_address WHERE user_id = ? AND is_deleted = 0 ORDER BY is_default DESC, update_time DESC";
        try {
            return executeQuery(sql, rs -> {
                List<Address> list = new ArrayList<>();
                try {
                    while (rs.next()) {
                        list.add(extractAddress(rs));
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                return list;
            }, userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public int insert(Address address) {
        String sql = "INSERT INTO kt_user_address (user_id, name, phone, province, city, district, detail, is_default, create_time, update_time, is_deleted) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), 0)";
        try {
            return executeUpdate(sql, address.getUserId(), address.getName(), address.getPhone(),
                    address.getProvince(), address.getCity(), address.getDistrict(), address.getDetail(),
                    address.getIsDefault());
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int update(Address address) {
        StringBuilder sql = new StringBuilder("UPDATE kt_user_address SET ");
        List<Object> params = new ArrayList<>();

        if (address.getName() != null) {
            sql.append("name=?, ");
            params.add(address.getName());
        }
        if (address.getPhone() != null) {
            sql.append("phone=?, ");
            params.add(address.getPhone());
        }
        if (address.getProvince() != null) {
            sql.append("province=?, ");
            params.add(address.getProvince());
        }
        if (address.getCity() != null) {
            sql.append("city=?, ");
            params.add(address.getCity());
        }
        if (address.getDistrict() != null) {
            sql.append("district=?, ");
            params.add(address.getDistrict());
        }
        if (address.getDetail() != null) {
            sql.append("detail=?, ");
            params.add(address.getDetail());
        }
        if (address.getIsDefault() != null) {
            sql.append("is_default=?, ");
            params.add(address.getIsDefault());
        }

        sql.append("update_time=NOW() WHERE id=? AND user_id=?");
        params.add(address.getId());
        params.add(address.getUserId());

        try {
            return executeUpdate(sql.toString(), params.toArray());
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int delete(String addressId) {
        String sql = "UPDATE kt_user_address SET is_deleted=1 WHERE id=?";
        try {
            return executeUpdate(sql, addressId);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public int clearDefault() {
        String sql = "UPDATE kt_user_address SET is_default=0 WHERE is_default=1 AND is_deleted = 0";
        try {
            return executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Address extractAddress(ResultSet rs) throws SQLException {
        Address address = new Address();
        address.setId(rs.getString("id"));
        address.setUserId(rs.getString("user_id"));
        address.setName(rs.getString("name"));
        address.setPhone(rs.getString("phone"));
        address.setProvince(rs.getString("province"));
        address.setCity(rs.getString("city"));
        address.setDistrict(rs.getString("district"));
        address.setDetail(rs.getString("detail"));
        address.setIsDefault(rs.getInt("is_default"));
        address.setIsDeleted(rs.getInt("is_deleted"));
        address.setCreateTime(rs.getTimestamp("create_time"));
        address.setUpdateTime(rs.getTimestamp("update_time"));
        return address;
    }
}
