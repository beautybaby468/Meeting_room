package com.example.meetingroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.meetingroom.common.BusinessException;
import com.example.meetingroom.common.StatusCode;
import com.example.meetingroom.dto.RoomQueryDTO;
import com.example.meetingroom.entity.MeetingBook;
import com.example.meetingroom.entity.MeetingRoom;
import com.example.meetingroom.mapper.MeetingBookMapper;
import com.example.meetingroom.mapper.MeetingRoomMapper;
import com.example.meetingroom.service.MeetingRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会议室业务实现
 */
@Service
public class MeetingRoomServiceImpl extends ServiceImpl<MeetingRoomMapper, MeetingRoom>
        implements MeetingRoomService {

    @Autowired
    private MeetingBookMapper bookMapper;

    @Override
    public IPage<MeetingRoom> queryPage(RoomQueryDTO query) {
        Page<MeetingRoom> page = new Page<>(query.getPage(), query.getSize());
        return baseMapper.selectByQuery(page, query);
    }

    @Override
    public List<MeetingRoom> listEnabled() {
        return baseMapper.selectList(new LambdaQueryWrapper<MeetingRoom>()
                .eq(MeetingRoom::getStatus, StatusCode.RoomStatus.ENABLED.getCode())
                .orderByDesc(MeetingRoom::getCreateTime));
    }

    /**
     * 删除会议室：若存在有效预定则拒绝删除（保证数据一致性，任务书要求）
     * 注意：此方法通过重写 removeById 实现删除前的校验
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(java.io.Serializable id) {
        // 查询该会议室是否存在有效预定（待审核/通过）
        LambdaQueryWrapper<MeetingBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingBook::getRoomId, id)
               .in(MeetingBook::getStatus,
                   StatusCode.BookingStatus.PENDING.getCode(),
                   StatusCode.BookingStatus.APPROVED.getCode());
        Long count = bookMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException("该会议室存在未完成的预定，无法删除");
        }
        return super.removeById(id);
    }
}
